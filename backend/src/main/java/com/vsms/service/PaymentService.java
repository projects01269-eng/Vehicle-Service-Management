package com.vsms.service;

import com.vsms.dto.PageResponse;
import com.vsms.dto.PaymentDTOs.*;
import com.vsms.entity.Invoice;
import com.vsms.entity.Payment;
import com.vsms.entity.enums.PaymentMethod;
import com.vsms.entity.enums.PaymentStatus;
import com.vsms.exception.BadRequestException;
import com.vsms.repository.InvoiceRepository;
import com.vsms.repository.PaymentRepository;
import com.vsms.repository.UserRepository;
import com.vsms.security.SecurityUtils;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;

@Service
public class PaymentService {

    private final PaymentRepository paymentRepository;
    private final InvoiceRepository invoiceRepository;
    private final InvoiceService invoiceService;
    private final UserRepository userRepository;
    private final CodeGenerator codeGenerator;

    public PaymentService(PaymentRepository paymentRepository,
                          InvoiceRepository invoiceRepository,
                          InvoiceService invoiceService,
                          UserRepository userRepository,
                          CodeGenerator codeGenerator) {
        this.paymentRepository = paymentRepository;
        this.invoiceRepository = invoiceRepository;
        this.invoiceService = invoiceService;
        this.userRepository = userRepository;
        this.codeGenerator = codeGenerator;
    }

    public PageResponse<PaymentResponse> list(String search, Long invoiceId, String methodStr, Pageable pageable) {
        String normalized = (search == null || search.isBlank()) ? null : search.trim();
        PaymentMethod method = null;
        if (methodStr != null && !methodStr.isBlank()) {
            try {
                method = PaymentMethod.valueOf(methodStr.trim().toUpperCase());
            } catch (IllegalArgumentException ex) {
                throw new BadRequestException("Invalid payment method: " + methodStr);
            }
        }
        Page<PaymentResponse> page = paymentRepository.searchPayments(normalized, invoiceId, method, pageable)
                .map(this::toResponse);
        return PageResponse.from(page);
    }

    @Transactional
    public PaymentResponse recordPayment(RecordPaymentRequest req) {
        Invoice invoice = invoiceService.findEntity(req.getInvoiceId());
        if (invoice.getPaymentStatus() == PaymentStatus.PAID) {
            throw new BadRequestException("Invoice " + invoice.getInvoiceNumber() + " is already fully paid");
        }

        BigDecimal balance = invoice.getTotalAmount().subtract(invoice.getPaidAmount());
        BigDecimal amount = req.getAmount().setScale(2, RoundingMode.HALF_UP);
        if (amount.compareTo(balance) > 0) {
            throw new BadRequestException("Payment amount (" + amount + ") exceeds balance due (" + balance + ")");
        }

        PaymentMethod method;
        try {
            method = PaymentMethod.valueOf(req.getPaymentMethod().trim().toUpperCase());
        } catch (IllegalArgumentException ex) {
            throw new BadRequestException("Invalid payment method: " + req.getPaymentMethod());
        }

        Payment payment = new Payment();
        payment.setPaymentReference(codeGenerator.generate("PAY"));
        payment.setInvoice(invoice);
        payment.setAmount(amount);
        payment.setPaymentMethod(method);
        payment.setTransactionId(req.getTransactionId());
        payment.setNotes(req.getNotes());
        Long userId = SecurityUtils.getCurrentUserId();
        if (userId != null) {
            payment.setRecordedByUser(userRepository.findById(userId).orElse(null));
        }

        BigDecimal newPaid = invoice.getPaidAmount().add(amount).setScale(2, RoundingMode.HALF_UP);
        invoice.setPaidAmount(newPaid);
        if (newPaid.compareTo(invoice.getTotalAmount()) >= 0) {
            invoice.setPaymentStatus(PaymentStatus.PAID);
        } else if (newPaid.compareTo(BigDecimal.ZERO) > 0) {
            invoice.setPaymentStatus(PaymentStatus.PARTIAL);
        }
        invoiceRepository.save(invoice);

        return toResponse(paymentRepository.save(payment));
    }

    public PaymentResponse toResponse(Payment p) {
        PaymentResponse r = new PaymentResponse();
        r.setId(p.getId());
        r.setPaymentReference(p.getPaymentReference());
        r.setInvoiceId(p.getInvoice().getId());
        r.setInvoiceNumber(p.getInvoice().getInvoiceNumber());
        r.setCustomerName(p.getInvoice().getCustomer().getFullName());
        r.setAmount(p.getAmount());
        r.setPaymentMethod(p.getPaymentMethod().name());
        r.setPaymentDate(p.getPaymentDate());
        r.setTransactionId(p.getTransactionId());
        r.setNotes(p.getNotes());
        r.setRecordedBy(p.getRecordedByUser() != null ? p.getRecordedByUser().getFullName() : "System");
        return r;
    }
}
