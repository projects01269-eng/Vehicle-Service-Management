package com.vsms.service;

import com.vsms.dto.PaymentDTOs.PaymentResponse;
import com.vsms.dto.PaymentDTOs.RecordPaymentRequest;
import com.vsms.entity.Customer;
import com.vsms.entity.Invoice;
import com.vsms.entity.Payment;
import com.vsms.entity.enums.PaymentStatus;
import com.vsms.exception.BadRequestException;
import com.vsms.repository.InvoiceRepository;
import com.vsms.repository.PaymentRepository;
import com.vsms.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class PaymentServiceTest {

    @Mock
    private PaymentRepository paymentRepository;
    @Mock
    private InvoiceRepository invoiceRepository;
    @Mock
    private InvoiceService invoiceService;
    @Mock
    private UserRepository userRepository;
    @Mock
    private CodeGenerator codeGenerator;

    @InjectMocks
    private PaymentService paymentService;

    private Invoice invoice;

    @BeforeEach
    void setUp() {
        Customer c = new Customer();
        c.setFullName("Rohan Mehta");

        invoice = new Invoice();
        invoice.setId(1L);
        invoice.setInvoiceNumber("INV-001");
        invoice.setCustomer(c);
        invoice.setTotalAmount(new BigDecimal("1000.00"));
        invoice.setPaidAmount(BigDecimal.ZERO);
        invoice.setPaymentStatus(PaymentStatus.UNPAID);
    }

    @Test
    void recordPayment_PartialThenPaid() {
        when(invoiceService.findEntity(1L)).thenReturn(invoice);
        when(codeGenerator.generate("PAY")).thenReturn("PAY-001", "PAY-002");
        when(paymentRepository.save(any(Payment.class))).thenAnswer(inv -> inv.getArgument(0));

        RecordPaymentRequest r1 = new RecordPaymentRequest();
        r1.setInvoiceId(1L);
        r1.setAmount(new BigDecimal("400.00"));
        r1.setPaymentMethod("UPI");

        PaymentResponse p1 = paymentService.recordPayment(r1);
        assertEquals("PAY-001", p1.getPaymentReference());
        assertEquals(PaymentStatus.PARTIAL, invoice.getPaymentStatus());
        assertEquals(new BigDecimal("400.00"), invoice.getPaidAmount());

        RecordPaymentRequest r2 = new RecordPaymentRequest();
        r2.setInvoiceId(1L);
        r2.setAmount(new BigDecimal("600.00"));
        r2.setPaymentMethod("CARD");

        paymentService.recordPayment(r2);
        assertEquals(PaymentStatus.PAID, invoice.getPaymentStatus());
        assertEquals(new BigDecimal("1000.00"), invoice.getPaidAmount());
    }

    @Test
    void recordPayment_ExceedsBalance_ThrowsBadRequest() {
        when(invoiceService.findEntity(1L)).thenReturn(invoice);

        RecordPaymentRequest req = new RecordPaymentRequest();
        req.setInvoiceId(1L);
        req.setAmount(new BigDecimal("1500.00"));
        req.setPaymentMethod("CASH");

        assertThrows(BadRequestException.class, () -> paymentService.recordPayment(req));
    }
}
