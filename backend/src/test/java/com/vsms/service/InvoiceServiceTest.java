package com.vsms.service;

import com.vsms.dto.InvoiceDTOs.GenerateInvoiceRequest;
import com.vsms.dto.InvoiceDTOs.InvoiceResponse;
import com.vsms.entity.*;
import com.vsms.exception.BadRequestException;
import com.vsms.repository.InvoiceRepository;
import com.vsms.repository.JobCardPartRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class InvoiceServiceTest {

    @Mock
    private InvoiceRepository invoiceRepository;
    @Mock
    private JobCardPartRepository jobCardPartRepository;
    @Mock
    private JobCardService jobCardService;
    @Mock
    private CodeGenerator codeGenerator;

    private InvoiceService invoiceService;
    private JobCard jobCard;

    @BeforeEach
    void setUp() {
        invoiceService = new InvoiceService(
                invoiceRepository, jobCardPartRepository, jobCardService, codeGenerator, new BigDecimal("18.00"));

        Customer customer = new Customer();
        customer.setId(1L);
        customer.setFullName("Priya Nair");
        customer.setPhone("9988776655");

        Vehicle vehicle = new Vehicle();
        vehicle.setId(2L);
        vehicle.setRegistrationNumber("KA01AB1234");
        vehicle.setMake("Honda");
        vehicle.setModel("City");

        ServiceBooking booking = new ServiceBooking();
        booking.setCustomer(customer);
        booking.setVehicle(vehicle);

        jobCard = new JobCard();
        jobCard.setId(10L);
        jobCard.setJobCardNumber("JC-TEST-01");
        jobCard.setBooking(booking);
        jobCard.setServiceCharge(new BigDecimal("1000.00"));
    }

    @Test
    void generateInvoice_CalculatesSubtotalDiscountTaxAndTotal() {
        JobCardPart partItem = new JobCardPart();
        SparePart sp = new SparePart();
        sp.setId(1L);
        sp.setPartCode("OIL-01");
        sp.setName("Oil Filter");
        partItem.setSparePart(sp);
        partItem.setQuantity(2);
        partItem.setUnitPrice(new BigDecimal("250.00"));
        partItem.setTotalPrice(new BigDecimal("500.00"));

        when(invoiceRepository.existsByJobCardId(10L)).thenReturn(false);
        when(jobCardService.findEntity(10L)).thenReturn(jobCard);
        when(jobCardPartRepository.findByJobCardId(10L)).thenReturn(List.of(partItem));
        when(codeGenerator.generate("INV")).thenReturn("INV-261219-TEST");
        when(invoiceRepository.save(any(Invoice.class))).thenAnswer(inv -> {
            Invoice i = inv.getArgument(0);
            i.setId(100L);
            return i;
        });

        GenerateInvoiceRequest req = new GenerateInvoiceRequest();
        req.setJobCardId(10L);
        req.setDiscountAmount(new BigDecimal("100.00"));
        req.setTaxRate(new BigDecimal("18.00"));

        InvoiceResponse resp = invoiceService.generate(req);

        // Subtotal = 1000 + 500 = 1500; Taxable = 1500 - 100 = 1400; Tax (18%) = 252; Total = 1652
        assertEquals(new BigDecimal("1500.00"), resp.getSubtotal());
        assertEquals(new BigDecimal("100.00"), resp.getDiscountAmount());
        assertEquals(new BigDecimal("252.00"), resp.getTaxAmount());
        assertEquals(new BigDecimal("1652.00"), resp.getTotalAmount());
        assertEquals("UNPAID", resp.getPaymentStatus());
    }

    @Test
    void generateInvoice_DiscountExceedsSubtotal_ThrowsBadRequest() {
        when(invoiceRepository.existsByJobCardId(10L)).thenReturn(false);
        when(jobCardService.findEntity(10L)).thenReturn(jobCard);
        when(jobCardPartRepository.findByJobCardId(10L)).thenReturn(List.of());

        GenerateInvoiceRequest req = new GenerateInvoiceRequest();
        req.setJobCardId(10L);
        req.setDiscountAmount(new BigDecimal("5000.00"));

        assertThrows(BadRequestException.class, () -> invoiceService.generate(req));
    }
}
