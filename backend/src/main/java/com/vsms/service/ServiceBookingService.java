package com.vsms.service;

import com.vsms.dto.BookingDTOs.*;
import com.vsms.dto.PageResponse;
import com.vsms.entity.*;
import com.vsms.entity.enums.ServiceStatus;
import com.vsms.exception.BadRequestException;
import com.vsms.exception.ResourceNotFoundException;
import com.vsms.repository.*;
import com.vsms.security.SecurityUtils;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;

@Service
public class ServiceBookingService {

    private final ServiceBookingRepository bookingRepository;
    private final CustomerService customerService;
    private final VehicleService vehicleService;
    private final ServiceCategoryService categoryService;
    private final EmployeeService employeeService;
    private final JobCardRepository jobCardRepository;
    private final UserRepository userRepository;
    private final CodeGenerator codeGenerator;

    public ServiceBookingService(ServiceBookingRepository bookingRepository,
                                 CustomerService customerService,
                                 VehicleService vehicleService,
                                 ServiceCategoryService categoryService,
                                 EmployeeService employeeService,
                                 JobCardRepository jobCardRepository,
                                 UserRepository userRepository,
                                 CodeGenerator codeGenerator) {
        this.bookingRepository = bookingRepository;
        this.customerService = customerService;
        this.vehicleService = vehicleService;
        this.categoryService = categoryService;
        this.employeeService = employeeService;
        this.jobCardRepository = jobCardRepository;
        this.userRepository = userRepository;
        this.codeGenerator = codeGenerator;
    }

    public PageResponse<BookingResponse> list(String search, String statusStr, Long mechanicId,
                                              LocalDate date, Pageable pageable) {
        String normalized = (search == null || search.isBlank()) ? null : search.trim();
        ServiceStatus status = parseStatusOptional(statusStr);
        Page<BookingResponse> page = bookingRepository.searchBookings(normalized, status, mechanicId, date, pageable)
                .map(this::toResponse);
        return PageResponse.from(page);
    }

    public BookingResponse getById(Long id) {
        return toResponse(findEntity(id));
    }

    @Transactional
    public BookingResponse create(BookingRequest req) {
        Customer customer = customerService.findEntity(req.getCustomerId());
        Vehicle vehicle = vehicleService.findEntity(req.getVehicleId());
        if (!vehicle.getCustomer().getId().equals(customer.getId())) {
            throw new BadRequestException("Selected vehicle does not belong to the selected customer");
        }
        ServiceCategory category = categoryService.findEntity(req.getServiceCategoryId());

        ServiceBooking b = new ServiceBooking();
        b.setBookingCode(codeGenerator.generate("BK"));
        b.setCustomer(customer);
        b.setVehicle(vehicle);
        b.setServiceCategory(category);
        b.setBookingDate(req.getBookingDate());
        b.setPreferredTimeSlot(req.getPreferredTimeSlot());
        b.setComplaintDescription(req.getComplaintDescription());
        b.setOdometerReading(req.getOdometerReading());

        if (req.getAssignedMechanicId() != null) {
            Employee mechanic = employeeService.findEntity(req.getAssignedMechanicId());
            b.setAssignedMechanic(mechanic);
            b.setStatus(ServiceStatus.ASSIGNED);
        } else {
            b.setStatus(ServiceStatus.PENDING);
        }

        Long userId = SecurityUtils.getCurrentUserId();
        if (userId != null) {
            b.setCreatedByUser(userRepository.findById(userId).orElse(null));
        }

        return toResponse(bookingRepository.save(b));
    }

    @Transactional
    public BookingResponse update(Long id, BookingRequest req) {
        ServiceBooking b = findEntity(id);
        Customer customer = customerService.findEntity(req.getCustomerId());
        Vehicle vehicle = vehicleService.findEntity(req.getVehicleId());
        if (!vehicle.getCustomer().getId().equals(customer.getId())) {
            throw new BadRequestException("Selected vehicle does not belong to the selected customer");
        }
        ServiceCategory category = categoryService.findEntity(req.getServiceCategoryId());

        b.setCustomer(customer);
        b.setVehicle(vehicle);
        b.setServiceCategory(category);
        b.setBookingDate(req.getBookingDate());
        b.setPreferredTimeSlot(req.getPreferredTimeSlot());
        b.setComplaintDescription(req.getComplaintDescription());
        b.setOdometerReading(req.getOdometerReading());
        if (req.getAssignedMechanicId() != null) {
            b.setAssignedMechanic(employeeService.findEntity(req.getAssignedMechanicId()));
            if (b.getStatus() == ServiceStatus.PENDING) {
                b.setStatus(ServiceStatus.ASSIGNED);
            }
        }
        return toResponse(bookingRepository.save(b));
    }

    @Transactional
    public BookingResponse assignMechanic(Long id, Long mechanicId) {
        ServiceBooking b = findEntity(id);
        Employee mechanic = employeeService.findEntity(mechanicId);
        b.setAssignedMechanic(mechanic);
        if (b.getStatus() == ServiceStatus.PENDING) {
            b.setStatus(ServiceStatus.ASSIGNED);
        }
        jobCardRepository.findByBookingId(id).ifPresent(jc -> {
            jc.setMechanic(mechanic);
            if (jc.getStatus() == ServiceStatus.PENDING) {
                jc.setStatus(ServiceStatus.ASSIGNED);
            }
            jobCardRepository.save(jc);
        });
        return toResponse(bookingRepository.save(b));
    }

    @Transactional
    public BookingResponse updateStatus(Long id, String statusStr) {
        ServiceBooking b = findEntity(id);
        ServiceStatus status = parseStatusRequired(statusStr);
        b.setStatus(status);
        return toResponse(bookingRepository.save(b));
    }

    @Transactional
    public void delete(Long id) {
        ServiceBooking b = findEntity(id);
        if (jobCardRepository.existsByBookingId(id)) {
            throw new BadRequestException("Cannot delete a booking that already has a job card");
        }
        bookingRepository.delete(b);
    }

    public ServiceBooking findEntity(Long id) {
        return bookingRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Service booking not found with id: " + id));
    }

    private ServiceStatus parseStatusOptional(String statusStr) {
        if (statusStr == null || statusStr.isBlank()) return null;
        return parseStatusRequired(statusStr);
    }

    private ServiceStatus parseStatusRequired(String statusStr) {
        try {
            return ServiceStatus.valueOf(statusStr.trim().toUpperCase());
        } catch (IllegalArgumentException ex) {
            throw new BadRequestException("Invalid service status: " + statusStr);
        }
    }

    public BookingResponse toResponse(ServiceBooking b) {
        BookingResponse r = new BookingResponse();
        r.setId(b.getId());
        r.setBookingCode(b.getBookingCode());
        r.setCustomerId(b.getCustomer().getId());
        r.setCustomerName(b.getCustomer().getFullName());
        r.setCustomerPhone(b.getCustomer().getPhone());
        r.setVehicleId(b.getVehicle().getId());
        r.setVehicleCode(b.getVehicle().getVehicleCode());
        r.setRegistrationNumber(b.getVehicle().getRegistrationNumber());
        r.setVehicleLabel(b.getVehicle().getMake() + " " + b.getVehicle().getModel() + " (" + b.getVehicle().getRegistrationNumber() + ")");
        r.setServiceCategoryId(b.getServiceCategory().getId());
        r.setServiceCategoryName(b.getServiceCategory().getName());
        if (b.getAssignedMechanic() != null) {
            r.setAssignedMechanicId(b.getAssignedMechanic().getId());
            r.setAssignedMechanicName(b.getAssignedMechanic().getFullName());
        }
        r.setBookingDate(b.getBookingDate());
        r.setPreferredTimeSlot(b.getPreferredTimeSlot());
        r.setComplaintDescription(b.getComplaintDescription());
        r.setStatus(b.getStatus().name());
        r.setOdometerReading(b.getOdometerReading());
        jobCardRepository.findByBookingId(b.getId()).ifPresent(jc -> {
            r.setJobCardId(jc.getId());
            r.setJobCardNumber(jc.getJobCardNumber());
        });
        r.setCreatedAt(b.getCreatedAt());
        return r;
    }
}
