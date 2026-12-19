package com.vsms.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;

public class InvoiceDTOs {

    public static class GenerateInvoiceRequest {
        @NotNull(message = "Job card ID is required")
        private Long jobCardId;

        @DecimalMin(value = "0.00", message = "Discount cannot be negative")
        private BigDecimal discountAmount = BigDecimal.ZERO;

        @DecimalMin(value = "0.00", message = "Tax rate cannot be negative")
        private BigDecimal taxRate;

        private LocalDate dueDate;
        private String notes;

        public Long getJobCardId() { return jobCardId; }
        public void setJobCardId(Long jobCardId) { this.jobCardId = jobCardId; }
        public BigDecimal getDiscountAmount() { return discountAmount; }
        public void setDiscountAmount(BigDecimal discountAmount) { this.discountAmount = discountAmount; }
        public BigDecimal getTaxRate() { return taxRate; }
        public void setTaxRate(BigDecimal taxRate) { this.taxRate = taxRate; }
        public LocalDate getDueDate() { return dueDate; }
        public void setDueDate(LocalDate dueDate) { this.dueDate = dueDate; }
        public String getNotes() { return notes; }
        public void setNotes(String notes) { this.notes = notes; }
    }

    public static class InvoiceResponse {
        private Long id;
        private String invoiceNumber;
        private Long jobCardId;
        private String jobCardNumber;
        private Long customerId;
        private String customerName;
        private String customerPhone;
        private Long vehicleId;
        private String registrationNumber;
        private String vehicleLabel;
        private BigDecimal serviceCharges;
        private BigDecimal partsCharges;
        private BigDecimal subtotal;
        private BigDecimal discountAmount;
        private BigDecimal taxRate;
        private BigDecimal taxAmount;
        private BigDecimal totalAmount;
        private BigDecimal paidAmount;
        private BigDecimal balanceDue;
        private String paymentStatus;
        private String notes;
        private Instant issuedAt;
        private LocalDate dueDate;
        private List<JobCardDTOs.JobCardPartResponse> partItems;

        public Long getId() { return id; }
        public void setId(Long id) { this.id = id; }
        public String getInvoiceNumber() { return invoiceNumber; }
        public void setInvoiceNumber(String invoiceNumber) { this.invoiceNumber = invoiceNumber; }
        public Long getJobCardId() { return jobCardId; }
        public void setJobCardId(Long jobCardId) { this.jobCardId = jobCardId; }
        public String getJobCardNumber() { return jobCardNumber; }
        public void setJobCardNumber(String jobCardNumber) { this.jobCardNumber = jobCardNumber; }
        public Long getCustomerId() { return customerId; }
        public void setCustomerId(Long customerId) { this.customerId = customerId; }
        public String getCustomerName() { return customerName; }
        public void setCustomerName(String customerName) { this.customerName = customerName; }
        public String getCustomerPhone() { return customerPhone; }
        public void setCustomerPhone(String customerPhone) { this.customerPhone = customerPhone; }
        public Long getVehicleId() { return vehicleId; }
        public void setVehicleId(Long vehicleId) { this.vehicleId = vehicleId; }
        public String getRegistrationNumber() { return registrationNumber; }
        public void setRegistrationNumber(String registrationNumber) { this.registrationNumber = registrationNumber; }
        public String getVehicleLabel() { return vehicleLabel; }
        public void setVehicleLabel(String vehicleLabel) { this.vehicleLabel = vehicleLabel; }
        public BigDecimal getServiceCharges() { return serviceCharges; }
        public void setServiceCharges(BigDecimal serviceCharges) { this.serviceCharges = serviceCharges; }
        public BigDecimal getPartsCharges() { return partsCharges; }
        public void setPartsCharges(BigDecimal partsCharges) { this.partsCharges = partsCharges; }
        public BigDecimal getSubtotal() { return subtotal; }
        public void setSubtotal(BigDecimal subtotal) { this.subtotal = subtotal; }
        public BigDecimal getDiscountAmount() { return discountAmount; }
        public void setDiscountAmount(BigDecimal discountAmount) { this.discountAmount = discountAmount; }
        public BigDecimal getTaxRate() { return taxRate; }
        public void setTaxRate(BigDecimal taxRate) { this.taxRate = taxRate; }
        public BigDecimal getTaxAmount() { return taxAmount; }
        public void setTaxAmount(BigDecimal taxAmount) { this.taxAmount = taxAmount; }
        public BigDecimal getTotalAmount() { return totalAmount; }
        public void setTotalAmount(BigDecimal totalAmount) { this.totalAmount = totalAmount; }
        public BigDecimal getPaidAmount() { return paidAmount; }
        public void setPaidAmount(BigDecimal paidAmount) { this.paidAmount = paidAmount; }
        public BigDecimal getBalanceDue() { return balanceDue; }
        public void setBalanceDue(BigDecimal balanceDue) { this.balanceDue = balanceDue; }
        public String getPaymentStatus() { return paymentStatus; }
        public void setPaymentStatus(String paymentStatus) { this.paymentStatus = paymentStatus; }
        public String getNotes() { return notes; }
        public void setNotes(String notes) { this.notes = notes; }
        public Instant getIssuedAt() { return issuedAt; }
        public void setIssuedAt(Instant issuedAt) { this.issuedAt = issuedAt; }
        public LocalDate getDueDate() { return dueDate; }
        public void setDueDate(LocalDate dueDate) { this.dueDate = dueDate; }
        public List<JobCardDTOs.JobCardPartResponse> getPartItems() { return partItems; }
        public void setPartItems(List<JobCardDTOs.JobCardPartResponse> partItems) { this.partItems = partItems; }
    }
}
