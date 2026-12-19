package com.vsms.service;

import com.vsms.dto.JobCardDTOs.*;
import com.vsms.dto.PageResponse;
import com.vsms.entity.*;
import com.vsms.entity.enums.ServiceStatus;
import com.vsms.exception.BadRequestException;
import com.vsms.exception.DuplicateResourceException;
import com.vsms.exception.ResourceNotFoundException;
import com.vsms.repository.*;
import com.vsms.security.SecurityUtils;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

@Service
public class JobCardService {

    private final JobCardRepository jobCardRepository;
    private final JobCardPartRepository jobCardPartRepository;
    private final ServiceBookingRepository bookingRepository;
    private final EmployeeRepository employeeRepository;
    private final InvoiceRepository invoiceRepository;
    private final SparePartService sparePartService;
    private final CodeGenerator codeGenerator;

    public JobCardService(JobCardRepository jobCardRepository,
                          JobCardPartRepository jobCardPartRepository,
                          ServiceBookingRepository bookingRepository,
                          EmployeeRepository employeeRepository,
                          InvoiceRepository invoiceRepository,
                          SparePartService sparePartService,
                          CodeGenerator codeGenerator) {
        this.jobCardRepository = jobCardRepository;
        this.jobCardPartRepository = jobCardPartRepository;
        this.bookingRepository = bookingRepository;
        this.employeeRepository = employeeRepository;
        this.invoiceRepository = invoiceRepository;
        this.sparePartService = sparePartService;
        this.codeGenerator = codeGenerator;
    }

    public PageResponse<JobCardResponse> list(String search, String statusStr, Long mechanicId, Pageable pageable) {
        String normalized = (search == null || search.isBlank()) ? null : search.trim();
        ServiceStatus status = (statusStr == null || statusStr.isBlank()) ? null : parseStatus(statusStr);

        Long effectiveMechanicId = mechanicId;
        if (SecurityUtils.hasRole("ROLE_MECHANIC") && effectiveMechanicId == null) {
            Long userId = SecurityUtils.getCurrentUserId();
            if (userId != null) {
                effectiveMechanicId = employeeRepository.findByUserId(userId)
                        .map(Employee::getId)
                        .orElse(null);
            }
        }

        Page<JobCardResponse> page = jobCardRepository.searchJobCards(normalized, status, effectiveMechanicId, pageable)
                .map(this::toResponse);
        return PageResponse.from(page);
    }

    public JobCardResponse getById(Long id) {
        return toResponse(findEntity(id));
    }

    @Transactional
    public JobCardResponse create(CreateJobCardRequest req) {
        if (jobCardRepository.existsByBookingId(req.getBookingId())) {
            throw new DuplicateResourceException("A job card already exists for booking id: " + req.getBookingId());
        }
        ServiceBooking booking = bookingRepository.findById(req.getBookingId())
                .orElseThrow(() -> new ResourceNotFoundException("Service booking not found with id: " + req.getBookingId()));

        JobCard jc = new JobCard();
        jc.setJobCardNumber(codeGenerator.generate("JC"));
        jc.setBooking(booking);

        Employee mechanic = null;
        if (req.getMechanicId() != null) {
            mechanic = employeeRepository.findById(req.getMechanicId())
                    .orElseThrow(() -> new ResourceNotFoundException("Mechanic not found with id: " + req.getMechanicId()));
        } else if (booking.getAssignedMechanic() != null) {
            mechanic = booking.getAssignedMechanic();
        }
        jc.setMechanic(mechanic);
        jc.setDiagnosisNotes(req.getDiagnosisNotes());
        jc.setServiceCharge(req.getServiceCharge() != null
                ? req.getServiceCharge()
                : booking.getServiceCategory().getBaseCharge());
        jc.setStatus(mechanic != null ? ServiceStatus.ASSIGNED : ServiceStatus.PENDING);

        booking.setAssignedMechanic(mechanic);
        booking.setStatus(jc.getStatus());
        bookingRepository.save(booking);

        return toResponse(jobCardRepository.save(jc));
    }

    @Transactional
    public JobCardResponse update(Long id, UpdateJobCardRequest req) {
        JobCard jc = findEntity(id);
        if (req.getMechanicId() != null) {
            Employee mechanic = employeeRepository.findById(req.getMechanicId())
                    .orElseThrow(() -> new ResourceNotFoundException("Mechanic not found with id: " + req.getMechanicId()));
            jc.setMechanic(mechanic);
            jc.getBooking().setAssignedMechanic(mechanic);
        }
        if (req.getDiagnosisNotes() != null) jc.setDiagnosisNotes(req.getDiagnosisNotes());
        if (req.getWorkPerformed() != null) jc.setWorkPerformed(req.getWorkPerformed());
        if (req.getServiceCharge() != null) jc.setServiceCharge(req.getServiceCharge());
        if (req.getLaborHours() != null) jc.setLaborHours(req.getLaborHours());

        if (req.getStatus() != null && !req.getStatus().isBlank()) {
            ServiceStatus newStatus = parseStatus(req.getStatus());
            jc.setStatus(newStatus);
            jc.getBooking().setStatus(newStatus);
            Instant now = Instant.now();
            if (newStatus == ServiceStatus.IN_PROGRESS && jc.getStartedAt() == null) {
                jc.setStartedAt(now);
            } else if (newStatus == ServiceStatus.COMPLETED && jc.getCompletedAt() == null) {
                jc.setCompletedAt(now);
            } else if (newStatus == ServiceStatus.DELIVERED && jc.getDeliveredAt() == null) {
                jc.setDeliveredAt(now);
            }
        }
        bookingRepository.save(jc.getBooking());
        return toResponse(jobCardRepository.save(jc));
    }

    @Transactional
    public JobCardResponse addPart(Long jobCardId, AddPartRequest req) {
        JobCard jc = findEntity(jobCardId);
        SparePart part = sparePartService.findEntity(req.getSparePartId());
        if (!Boolean.TRUE.equals(part.getActive())) {
            throw new BadRequestException("Spare part is inactive: " + part.getPartCode());
        }

        // Automatically deduct inventory and record inventory transaction
        sparePartService.deductForJobCard(part, jc, req.getQuantity());

        JobCardPart item = new JobCardPart();
        item.setJobCard(jc);
        item.setSparePart(part);
        item.setQuantity(req.getQuantity());
        item.setUnitPrice(part.getUnitPrice());
        item.setTotalPrice(part.getUnitPrice().multiply(BigDecimal.valueOf(req.getQuantity())));
        jobCardPartRepository.save(item);

        return toResponse(findEntity(jobCardId));
    }

    @Transactional
    public JobCardResponse removePart(Long jobCardId, Long jobCardPartId) {
        JobCard jc = findEntity(jobCardId);
        JobCardPart item = jobCardPartRepository.findById(jobCardPartId)
                .orElseThrow(() -> new ResourceNotFoundException("Job card part item not found"));
        if (!item.getJobCard().getId().equals(jc.getId())) {
            throw new BadRequestException("Part item does not belong to this job card");
        }
        // Automatically return stock to inventory
        sparePartService.returnFromJobCard(item.getSparePart(), jc, item.getQuantity());
        jobCardPartRepository.delete(item);
        return toResponse(findEntity(jobCardId));
    }

    public JobCard findEntity(Long id) {
        return jobCardRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Job card not found with id: " + id));
    }

    private ServiceStatus parseStatus(String statusStr) {
        try {
            return ServiceStatus.valueOf(statusStr.trim().toUpperCase());
        } catch (IllegalArgumentException ex) {
            throw new BadRequestException("Invalid service status: " + statusStr);
        }
    }

    public JobCardResponse toResponse(JobCard jc) {
        JobCardResponse r = new JobCardResponse();
        r.setId(jc.getId());
        r.setJobCardNumber(jc.getJobCardNumber());
        ServiceBooking b = jc.getBooking();
        r.setBookingId(b.getId());
        r.setBookingCode(b.getBookingCode());
        r.setCustomerId(b.getCustomer().getId());
        r.setCustomerName(b.getCustomer().getFullName());
        r.setVehicleId(b.getVehicle().getId());
        r.setRegistrationNumber(b.getVehicle().getRegistrationNumber());
        r.setVehicleLabel(b.getVehicle().getMake() + " " + b.getVehicle().getModel());
        r.setServiceCategoryName(b.getServiceCategory().getName());
        if (jc.getMechanic() != null) {
            r.setMechanicId(jc.getMechanic().getId());
            r.setMechanicName(jc.getMechanic().getFullName());
        }
        r.setDiagnosisNotes(jc.getDiagnosisNotes());
        r.setWorkPerformed(jc.getWorkPerformed());
        r.setServiceCharge(jc.getServiceCharge());
        r.setLaborHours(jc.getLaborHours());
        r.setStatus(jc.getStatus().name());
        r.setStartedAt(jc.getStartedAt());
        r.setCompletedAt(jc.getCompletedAt());
        r.setDeliveredAt(jc.getDeliveredAt());
        r.setCreatedAt(jc.getCreatedAt());

        List<JobCardPart> partEntities = jobCardPartRepository.findByJobCardId(jc.getId());
        List<JobCardPartResponse> partResponses = partEntities.stream().map(this::toPartResponse).toList();
        r.setParts(partResponses);
        BigDecimal partsTotal = partEntities.stream()
                .map(JobCardPart::getTotalPrice)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        r.setPartsTotal(partsTotal);

        invoiceRepository.findByJobCardId(jc.getId()).ifPresent(inv -> {
            r.setInvoiceId(inv.getId());
            r.setInvoiceNumber(inv.getInvoiceNumber());
        });
        return r;
    }

    public JobCardPartResponse toPartResponse(JobCardPart item) {
        JobCardPartResponse r = new JobCardPartResponse();
        r.setId(item.getId());
        r.setSparePartId(item.getSparePart().getId());
        r.setPartCode(item.getSparePart().getPartCode());
        r.setPartName(item.getSparePart().getName());
        r.setQuantity(item.getQuantity());
        r.setUnitPrice(item.getUnitPrice());
        r.setTotalPrice(item.getTotalPrice());
        return r;
    }
}
