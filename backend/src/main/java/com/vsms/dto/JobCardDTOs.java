package com.vsms.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

public class JobCardDTOs {

    public static class CreateJobCardRequest {
        @NotNull(message = "Booking ID is required")
        private Long bookingId;

        private Long mechanicId;
        private String diagnosisNotes;

        @DecimalMin(value = "0.00")
        private BigDecimal serviceCharge;

        public Long getBookingId() { return bookingId; }
        public void setBookingId(Long bookingId) { this.bookingId = bookingId; }
        public Long getMechanicId() { return mechanicId; }
        public void setMechanicId(Long mechanicId) { this.mechanicId = mechanicId; }
        public String getDiagnosisNotes() { return diagnosisNotes; }
        public void setDiagnosisNotes(String diagnosisNotes) { this.diagnosisNotes = diagnosisNotes; }
        public BigDecimal getServiceCharge() { return serviceCharge; }
        public void setServiceCharge(BigDecimal serviceCharge) { this.serviceCharge = serviceCharge; }
    }

    public static class UpdateJobCardRequest {
        private Long mechanicId;
        private String diagnosisNotes;
        private String workPerformed;

        @DecimalMin(value = "0.00")
        private BigDecimal serviceCharge;

        @DecimalMin(value = "0.00")
        private BigDecimal laborHours;

        private String status;

        public Long getMechanicId() { return mechanicId; }
        public void setMechanicId(Long mechanicId) { this.mechanicId = mechanicId; }
        public String getDiagnosisNotes() { return diagnosisNotes; }
        public void setDiagnosisNotes(String diagnosisNotes) { this.diagnosisNotes = diagnosisNotes; }
        public String getWorkPerformed() { return workPerformed; }
        public void setWorkPerformed(String workPerformed) { this.workPerformed = workPerformed; }
        public BigDecimal getServiceCharge() { return serviceCharge; }
        public void setServiceCharge(BigDecimal serviceCharge) { this.serviceCharge = serviceCharge; }
        public BigDecimal getLaborHours() { return laborHours; }
        public void setLaborHours(BigDecimal laborHours) { this.laborHours = laborHours; }
        public String getStatus() { return status; }
        public void setStatus(String status) { this.status = status; }
    }

    public static class AddPartRequest {
        @NotNull(message = "Spare part ID is required")
        private Long sparePartId;

        @NotNull(message = "Quantity is required")
        @Min(value = 1, message = "Quantity must be at least 1")
        private Integer quantity;

        public Long getSparePartId() { return sparePartId; }
        public void setSparePartId(Long sparePartId) { this.sparePartId = sparePartId; }
        public Integer getQuantity() { return quantity; }
        public void setQuantity(Integer quantity) { this.quantity = quantity; }
    }

    public static class JobCardPartResponse {
        private Long id;
        private Long sparePartId;
        private String partCode;
        private String partName;
        private Integer quantity;
        private BigDecimal unitPrice;
        private BigDecimal totalPrice;

        public Long getId() { return id; }
        public void setId(Long id) { this.id = id; }
        public Long getSparePartId() { return sparePartId; }
        public void setSparePartId(Long sparePartId) { this.sparePartId = sparePartId; }
        public String getPartCode() { return partCode; }
        public void setPartCode(String partCode) { this.partCode = partCode; }
        public String getPartName() { return partName; }
        public void setPartName(String partName) { this.partName = partName; }
        public Integer getQuantity() { return quantity; }
        public void setQuantity(Integer quantity) { this.quantity = quantity; }
        public BigDecimal getUnitPrice() { return unitPrice; }
        public void setUnitPrice(BigDecimal unitPrice) { this.unitPrice = unitPrice; }
        public BigDecimal getTotalPrice() { return totalPrice; }
        public void setTotalPrice(BigDecimal totalPrice) { this.totalPrice = totalPrice; }
    }

    public static class JobCardResponse {
        private Long id;
        private String jobCardNumber;
        private Long bookingId;
        private String bookingCode;
        private Long customerId;
        private String customerName;
        private Long vehicleId;
        private String registrationNumber;
        private String vehicleLabel;
        private String serviceCategoryName;
        private Long mechanicId;
        private String mechanicName;
        private String diagnosisNotes;
        private String workPerformed;
        private BigDecimal serviceCharge;
        private BigDecimal partsTotal;
        private BigDecimal laborHours;
        private String status;
        private Long invoiceId;
        private String invoiceNumber;
        private Instant startedAt;
        private Instant completedAt;
        private Instant deliveredAt;
        private Instant createdAt;
        private List<JobCardPartResponse> parts;

        public Long getId() { return id; }
        public void setId(Long id) { this.id = id; }
        public String getJobCardNumber() { return jobCardNumber; }
        public void setJobCardNumber(String jobCardNumber) { this.jobCardNumber = jobCardNumber; }
        public Long getBookingId() { return bookingId; }
        public void setBookingId(Long bookingId) { this.bookingId = bookingId; }
        public String getBookingCode() { return bookingCode; }
        public void setBookingCode(String bookingCode) { this.bookingCode = bookingCode; }
        public Long getCustomerId() { return customerId; }
        public void setCustomerId(Long customerId) { this.customerId = customerId; }
        public String getCustomerName() { return customerName; }
        public void setCustomerName(String customerName) { this.customerName = customerName; }
        public Long getVehicleId() { return vehicleId; }
        public void setVehicleId(Long vehicleId) { this.vehicleId = vehicleId; }
        public String getRegistrationNumber() { return registrationNumber; }
        public void setRegistrationNumber(String registrationNumber) { this.registrationNumber = registrationNumber; }
        public String getVehicleLabel() { return vehicleLabel; }
        public void setVehicleLabel(String vehicleLabel) { this.vehicleLabel = vehicleLabel; }
        public String getServiceCategoryName() { return serviceCategoryName; }
        public void setServiceCategoryName(String serviceCategoryName) { this.serviceCategoryName = serviceCategoryName; }
        public Long getMechanicId() { return mechanicId; }
        public void setMechanicId(Long mechanicId) { this.mechanicId = mechanicId; }
        public String getMechanicName() { return mechanicName; }
        public void setMechanicName(String mechanicName) { this.mechanicName = mechanicName; }
        public String getDiagnosisNotes() { return diagnosisNotes; }
        public void setDiagnosisNotes(String diagnosisNotes) { this.diagnosisNotes = diagnosisNotes; }
        public String getWorkPerformed() { return workPerformed; }
        public void setWorkPerformed(String workPerformed) { this.workPerformed = workPerformed; }
        public BigDecimal getServiceCharge() { return serviceCharge; }
        public void setServiceCharge(BigDecimal serviceCharge) { this.serviceCharge = serviceCharge; }
        public BigDecimal getPartsTotal() { return partsTotal; }
        public void setPartsTotal(BigDecimal partsTotal) { this.partsTotal = partsTotal; }
        public BigDecimal getLaborHours() { return laborHours; }
        public void setLaborHours(BigDecimal laborHours) { this.laborHours = laborHours; }
        public String getStatus() { return status; }
        public void setStatus(String status) { this.status = status; }
        public Long getInvoiceId() { return invoiceId; }
        public void setInvoiceId(Long invoiceId) { this.invoiceId = invoiceId; }
        public String getInvoiceNumber() { return invoiceNumber; }
        public void setInvoiceNumber(String invoiceNumber) { this.invoiceNumber = invoiceNumber; }
        public Instant getStartedAt() { return startedAt; }
        public void setStartedAt(Instant startedAt) { this.startedAt = startedAt; }
        public Instant getCompletedAt() { return completedAt; }
        public void setCompletedAt(Instant completedAt) { this.completedAt = completedAt; }
        public Instant getDeliveredAt() { return deliveredAt; }
        public void setDeliveredAt(Instant deliveredAt) { this.deliveredAt = deliveredAt; }
        public Instant getCreatedAt() { return createdAt; }
        public void setCreatedAt(Instant createdAt) { this.createdAt = createdAt; }
        public List<JobCardPartResponse> getParts() { return parts; }
        public void setParts(List<JobCardPartResponse> parts) { this.parts = parts; }
    }
}
