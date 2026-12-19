package com.vsms.service;

import com.vsms.dto.InvoiceDTOs.*;
import com.vsms.dto.PageResponse;
import com.vsms.entity.*;
import com.vsms.entity.enums.PaymentStatus;
import com.vsms.exception.BadRequestException;
import com.vsms.exception.DuplicateResourceException;
import com.vsms.exception.ResourceNotFoundException;
import com.vsms.repository.InvoiceRepository;
import com.vsms.repository.JobCardPartRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;

@Service
public class InvoiceService {

    private final InvoiceRepository invoiceRepository;
    private final JobCardPartRepository jobCardPartRepository;
    private final JobCardService jobCardService;
    private final CodeGenerator codeGenerator;
    private final BigDecimal defaultTaxRate;

    public InvoiceService(InvoiceRepository invoiceRepository,
                          JobCardPartRepository jobCardPartRepository,
                          JobCardService jobCardService,
                          CodeGenerator codeGenerator,
                          @Value("${app.billing.default-tax-rate:18.00}") BigDecimal defaultTaxRate) {
        this.invoiceRepository = invoiceRepository;
        this.jobCardPartRepository = jobCardPartRepository;
        this.jobCardService = jobCardService;
        this.codeGenerator = codeGenerator;
        this.defaultTaxRate = defaultTaxRate;
    }

    public PageResponse<InvoiceResponse> list(String search, String statusStr, Pageable pageable) {
        String normalized = (search == null || search.isBlank()) ? null : search.trim();
        PaymentStatus status = null;
        if (statusStr != null && !statusStr.isBlank()) {
            try {
                status = PaymentStatus.valueOf(statusStr.trim().toUpperCase());
            } catch (IllegalArgumentException ex) {
                throw new BadRequestException("Invalid payment status: " + statusStr);
            }
        }
        Page<InvoiceResponse> page = invoiceRepository.searchInvoices(normalized, status, pageable)
                .map(this::toResponse);
        return PageResponse.from(page);
    }

    public InvoiceResponse getById(Long id) {
        return toResponse(findEntity(id));
    }

    @Transactional
    public InvoiceResponse generate(GenerateInvoiceRequest req) {
        if (invoiceRepository.existsByJobCardId(req.getJobCardId())) {
            throw new DuplicateResourceException("An invoice has already been generated for job card id: " + req.getJobCardId());
        }
        JobCard jc = jobCardService.findEntity(req.getJobCardId());

        BigDecimal serviceCharges = jc.getServiceCharge() != null ? jc.getServiceCharge() : BigDecimal.ZERO;
        List<JobCardPart> parts = jobCardPartRepository.findByJobCardId(jc.getId());
        BigDecimal partsCharges = parts.stream()
                .map(JobCardPart::getTotalPrice)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal subtotal = serviceCharges.add(partsCharges).setScale(2, RoundingMode.HALF_UP);
        BigDecimal discount = req.getDiscountAmount() != null
                ? req.getDiscountAmount().setScale(2, RoundingMode.HALF_UP)
                : BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);
        if (discount.compareTo(subtotal) > 0) {
            throw new BadRequestException("Discount cannot exceed subtotal (" + subtotal + ")");
        }

        BigDecimal taxableAmount = subtotal.subtract(discount);
        BigDecimal taxRate = req.getTaxRate() != null ? req.getTaxRate() : defaultTaxRate;
        BigDecimal taxAmount = taxableAmount.multiply(taxRate)
                .divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP);
        BigDecimal totalAmount = taxableAmount.add(taxAmount).setScale(2, RoundingMode.HALF_UP);

        Invoice invoice = new Invoice();
        invoice.setInvoiceNumber(codeGenerator.generate("INV"));
        invoice.setJobCard(jc);
        invoice.setCustomer(jc.getBooking().getCustomer());
        invoice.setVehicle(jc.getBooking().getVehicle());
        invoice.setServiceCharges(serviceCharges.setScale(2, RoundingMode.HALF_UP));
        invoice.setPartsCharges(partsCharges.setScale(2, RoundingMode.HALF_UP));
        invoice.setSubtotal(subtotal);
        invoice.setDiscountAmount(discount);
        invoice.setTaxRate(taxRate.setScale(2, RoundingMode.HALF_UP));
        invoice.setTaxAmount(taxAmount);
        invoice.setTotalAmount(totalAmount);
        invoice.setPaidAmount(BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP));
        invoice.setPaymentStatus(totalAmount.compareTo(BigDecimal.ZERO) == 0 ? PaymentStatus.PAID : PaymentStatus.UNPAID);
        invoice.setDueDate(req.getDueDate());
        invoice.setNotes(req.getNotes());

        return toResponse(invoiceRepository.save(invoice));
    }

    public Invoice findEntity(Long id) {
        return invoiceRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Invoice not found with id: " + id));
    }

    public InvoiceResponse toResponse(Invoice inv) {
        InvoiceResponse r = new InvoiceResponse();
        r.setId(inv.getId());
        r.setInvoiceNumber(inv.getInvoiceNumber());
        r.setJobCardId(inv.getJobCard().getId());
        r.setJobCardNumber(inv.getJobCard().getJobCardNumber());
        r.setCustomerId(inv.getCustomer().getId());
        r.setCustomerName(inv.getCustomer().getFullName());
        r.setCustomerPhone(inv.getCustomer().getPhone());
        r.setVehicleId(inv.getVehicle().getId());
        r.setRegistrationNumber(inv.getVehicle().getRegistrationNumber());
        r.setVehicleLabel(inv.getVehicle().getMake() + " " + inv.getVehicle().getModel());
        r.setServiceCharges(inv.getServiceCharges());
        r.setPartsCharges(inv.getPartsCharges());
        r.setSubtotal(inv.getSubtotal());
        r.setDiscountAmount(inv.getDiscountAmount());
        r.setTaxRate(inv.getTaxRate());
        r.setTaxAmount(inv.getTaxAmount());
        r.setTotalAmount(inv.getTotalAmount());
        r.setPaidAmount(inv.getPaidAmount());
        BigDecimal balance = inv.getTotalAmount().subtract(inv.getPaidAmount());
        r.setBalanceDue(balance.max(BigDecimal.ZERO));
        r.setPaymentStatus(inv.getPaymentStatus().name());
        r.setNotes(inv.getNotes());
        r.setIssuedAt(inv.getIssuedAt());
        r.setDueDate(inv.getDueDate());
        r.setPartItems(jobCardPartRepository.findByJobCardId(inv.getJobCard().getId()).stream()
                .map(jobCardService::toPartResponse).toList());
        return r;
    }
}
