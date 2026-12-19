package com.vsms.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.time.Instant;

public class VehicleDTOs {

    public static class VehicleRequest {
        @NotNull(message = "Customer is required")
        private Long customerId;

        @NotBlank(message = "Registration number is required")
        private String registrationNumber;

        @NotBlank(message = "Make is required")
        private String make;

        @NotBlank(message = "Model is required")
        private String model;

        @NotNull(message = "Manufacture year is required")
        @Min(value = 1950, message = "Year must be >= 1950")
        @Max(value = 2100, message = "Year must be <= 2100")
        private Integer manufactureYear;

        @NotBlank(message = "Vehicle type is required")
        private String vehicleType;

        @NotBlank(message = "Fuel type is required")
        private String fuelType;

        private String vinChassisNumber;
        private String color;

        @Min(value = 0, message = "Mileage cannot be negative")
        private Integer currentMileage = 0;

        public Long getCustomerId() { return customerId; }
        public void setCustomerId(Long customerId) { this.customerId = customerId; }
        public String getRegistrationNumber() { return registrationNumber; }
        public void setRegistrationNumber(String registrationNumber) { this.registrationNumber = registrationNumber; }
        public String getMake() { return make; }
        public void setMake(String make) { this.make = make; }
        public String getModel() { return model; }
        public void setModel(String model) { this.model = model; }
        public Integer getManufactureYear() { return manufactureYear; }
        public void setManufactureYear(Integer manufactureYear) { this.manufactureYear = manufactureYear; }
        public String getVehicleType() { return vehicleType; }
        public void setVehicleType(String vehicleType) { this.vehicleType = vehicleType; }
        public String getFuelType() { return fuelType; }
        public void setFuelType(String fuelType) { this.fuelType = fuelType; }
        public String getVinChassisNumber() { return vinChassisNumber; }
        public void setVinChassisNumber(String vinChassisNumber) { this.vinChassisNumber = vinChassisNumber; }
        public String getColor() { return color; }
        public void setColor(String color) { this.color = color; }
        public Integer getCurrentMileage() { return currentMileage; }
        public void setCurrentMileage(Integer currentMileage) { this.currentMileage = currentMileage; }
    }

    public static class VehicleResponse {
        private Long id;
        private String vehicleCode;
        private Long customerId;
        private String customerCode;
        private String customerName;
        private String customerPhone;
        private String registrationNumber;
        private String make;
        private String model;
        private Integer manufactureYear;
        private String vehicleType;
        private String fuelType;
        private String vinChassisNumber;
        private String color;
        private Integer currentMileage;
        private Instant createdAt;

        public Long getId() { return id; }
        public void setId(Long id) { this.id = id; }
        public String getVehicleCode() { return vehicleCode; }
        public void setVehicleCode(String vehicleCode) { this.vehicleCode = vehicleCode; }
        public Long getCustomerId() { return customerId; }
        public void setCustomerId(Long customerId) { this.customerId = customerId; }
        public String getCustomerCode() { return customerCode; }
        public void setCustomerCode(String customerCode) { this.customerCode = customerCode; }
        public String getCustomerName() { return customerName; }
        public void setCustomerName(String customerName) { this.customerName = customerName; }
        public String getCustomerPhone() { return customerPhone; }
        public void setCustomerPhone(String customerPhone) { this.customerPhone = customerPhone; }
        public String getRegistrationNumber() { return registrationNumber; }
        public void setRegistrationNumber(String registrationNumber) { this.registrationNumber = registrationNumber; }
        public String getMake() { return make; }
        public void setMake(String make) { this.make = make; }
        public String getModel() { return model; }
        public void setModel(String model) { this.model = model; }
        public Integer getManufactureYear() { return manufactureYear; }
        public void setManufactureYear(Integer manufactureYear) { this.manufactureYear = manufactureYear; }
        public String getVehicleType() { return vehicleType; }
        public void setVehicleType(String vehicleType) { this.vehicleType = vehicleType; }
        public String getFuelType() { return fuelType; }
        public void setFuelType(String fuelType) { this.fuelType = fuelType; }
        public String getVinChassisNumber() { return vinChassisNumber; }
        public void setVinChassisNumber(String vinChassisNumber) { this.vinChassisNumber = vinChassisNumber; }
        public String getColor() { return color; }
        public void setColor(String color) { this.color = color; }
        public Integer getCurrentMileage() { return currentMileage; }
        public void setCurrentMileage(Integer currentMileage) { this.currentMileage = currentMileage; }
        public Instant getCreatedAt() { return createdAt; }
        public void setCreatedAt(Instant createdAt) { this.createdAt = createdAt; }
    }
}
