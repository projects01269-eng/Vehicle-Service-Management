package com.vsms.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import java.time.Instant;
import java.time.LocalDate;

public class BookingDTOs {

    public static class BookingRequest {
        @NotNull(message = "Customer is required")
        private Long customerId;

        @NotNull(message = "Vehicle is required")
        private Long vehicleId;

        @NotNull(message = "Service category is required")
        private Long serviceCategoryId;

        private Long assignedMechanicId;

        @NotNull(message = "Booking date is required")
        private LocalDate bookingDate;

        private String preferredTimeSlot;
        private String complaintDescription;

        @Min(value = 0, message = "Odometer reading cannot be negative")
        private Integer odometerReading;

        public Long getCustomerId() { return customerId; }
        public void setCustomerId(Long customerId) { this.customerId = customerId; }
        public Long getVehicleId() { return vehicleId; }
        public void setVehicleId(Long vehicleId) { this.vehicleId = vehicleId; }
        public Long getServiceCategoryId() { return serviceCategoryId; }
        public void setServiceCategoryId(Long serviceCategoryId) { this.serviceCategoryId = serviceCategoryId; }
        public Long getAssignedMechanicId() { return assignedMechanicId; }
        public void setAssignedMechanicId(Long assignedMechanicId) { this.assignedMechanicId = assignedMechanicId; }
        public LocalDate getBookingDate() { return bookingDate; }
        public void setBookingDate(LocalDate bookingDate) { this.bookingDate = bookingDate; }
        public String getPreferredTimeSlot() { return preferredTimeSlot; }
        public void setPreferredTimeSlot(String preferredTimeSlot) { this.preferredTimeSlot = preferredTimeSlot; }
        public String getComplaintDescription() { return complaintDescription; }
        public void setComplaintDescription(String complaintDescription) { this.complaintDescription = complaintDescription; }
        public Integer getOdometerReading() { return odometerReading; }
        public void setOdometerReading(Integer odometerReading) { this.odometerReading = odometerReading; }
    }

    public static class AssignMechanicRequest {
        @NotNull(message = "Mechanic is required")
        private Long mechanicId;

        public Long getMechanicId() { return mechanicId; }
        public void setMechanicId(Long mechanicId) { this.mechanicId = mechanicId; }
    }

    public static class StatusUpdateRequest {
        @NotNull(message = "Status is required")
        private String status;

        public String getStatus() { return status; }
        public void setStatus(String status) { this.status = status; }
    }

    public static class BookingResponse {
        private Long id;
        private String bookingCode;
        private Long customerId;
        private String customerName;
        private String customerPhone;
        private Long vehicleId;
        private String vehicleCode;
        private String registrationNumber;
        private String vehicleLabel;
        private Long serviceCategoryId;
        private String serviceCategoryName;
        private Long assignedMechanicId;
        private String assignedMechanicName;
        private LocalDate bookingDate;
        private String preferredTimeSlot;
        private String complaintDescription;
        private String status;
        private Integer odometerReading;
        private Long jobCardId;
        private String jobCardNumber;
        private Instant createdAt;

        public Long getId() { return id; }
        public void setId(Long id) { this.id = id; }
        public String getBookingCode() { return bookingCode; }
        public void setBookingCode(String bookingCode) { this.bookingCode = bookingCode; }
        public Long getCustomerId() { return customerId; }
        public void setCustomerId(Long customerId) { this.customerId = customerId; }
        public String getCustomerName() { return customerName; }
        public void setCustomerName(String customerName) { this.customerName = customerName; }
        public String getCustomerPhone() { return customerPhone; }
        public void setCustomerPhone(String customerPhone) { this.customerPhone = customerPhone; }
        public Long getVehicleId() { return vehicleId; }
        public void setVehicleId(Long vehicleId) { this.vehicleId = vehicleId; }
        public String getVehicleCode() { return vehicleCode; }
        public void setVehicleCode(String vehicleCode) { this.vehicleCode = vehicleCode; }
        public String getRegistrationNumber() { return registrationNumber; }
        public void setRegistrationNumber(String registrationNumber) { this.registrationNumber = registrationNumber; }
        public String getVehicleLabel() { return vehicleLabel; }
        public void setVehicleLabel(String vehicleLabel) { this.vehicleLabel = vehicleLabel; }
        public Long getServiceCategoryId() { return serviceCategoryId; }
        public void setServiceCategoryId(Long serviceCategoryId) { this.serviceCategoryId = serviceCategoryId; }
        public String getServiceCategoryName() { return serviceCategoryName; }
        public void setServiceCategoryName(String serviceCategoryName) { this.serviceCategoryName = serviceCategoryName; }
        public Long getAssignedMechanicId() { return assignedMechanicId; }
        public void setAssignedMechanicId(Long assignedMechanicId) { this.assignedMechanicId = assignedMechanicId; }
        public String getAssignedMechanicName() { return assignedMechanicName; }
        public void setAssignedMechanicName(String assignedMechanicName) { this.assignedMechanicName = assignedMechanicName; }
        public LocalDate getBookingDate() { return bookingDate; }
        public void setBookingDate(LocalDate bookingDate) { this.bookingDate = bookingDate; }
        public String getPreferredTimeSlot() { return preferredTimeSlot; }
        public void setPreferredTimeSlot(String preferredTimeSlot) { this.preferredTimeSlot = preferredTimeSlot; }
        public String getComplaintDescription() { return complaintDescription; }
        public void setComplaintDescription(String complaintDescription) { this.complaintDescription = complaintDescription; }
        public String getStatus() { return status; }
        public void setStatus(String status) { this.status = status; }
        public Integer getOdometerReading() { return odometerReading; }
        public void setOdometerReading(Integer odometerReading) { this.odometerReading = odometerReading; }
        public Long getJobCardId() { return jobCardId; }
        public void setJobCardId(Long jobCardId) { this.jobCardId = jobCardId; }
        public String getJobCardNumber() { return jobCardNumber; }
        public void setJobCardNumber(String jobCardNumber) { this.jobCardNumber = jobCardNumber; }
        public Instant getCreatedAt() { return createdAt; }
        public void setCreatedAt(Instant createdAt) { this.createdAt = createdAt; }
    }
}
