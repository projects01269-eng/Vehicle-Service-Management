package com.vsms.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.time.Instant;

public class ServiceCategoryDTOs {

    public static class ServiceCategoryRequest {
        @NotBlank(message = "Code is required")
        private String code;

        @NotBlank(message = "Name is required")
        private String name;

        private String description;

        @NotNull(message = "Base charge is required")
        @DecimalMin(value = "0.00", message = "Base charge cannot be negative")
        private BigDecimal baseCharge;

        @NotNull(message = "Estimated hours is required")
        @DecimalMin(value = "0.00", message = "Estimated hours cannot be negative")
        private BigDecimal estimatedHours;

        private Boolean active = true;

        public String getCode() { return code; }
        public void setCode(String code) { this.code = code; }
        public String getName() { return name; }
        public void setName(String name) { this.name = name; }
        public String getDescription() { return description; }
        public void setDescription(String description) { this.description = description; }
        public BigDecimal getBaseCharge() { return baseCharge; }
        public void setBaseCharge(BigDecimal baseCharge) { this.baseCharge = baseCharge; }
        public BigDecimal getEstimatedHours() { return estimatedHours; }
        public void setEstimatedHours(BigDecimal estimatedHours) { this.estimatedHours = estimatedHours; }
        public Boolean getActive() { return active; }
        public void setActive(Boolean active) { this.active = active; }
    }

    public static class ServiceCategoryResponse {
        private Long id;
        private String code;
        private String name;
        private String description;
        private BigDecimal baseCharge;
        private BigDecimal estimatedHours;
        private Boolean active;
        private Instant createdAt;

        public Long getId() { return id; }
        public void setId(Long id) { this.id = id; }
        public String getCode() { return code; }
        public void setCode(String code) { this.code = code; }
        public String getName() { return name; }
        public void setName(String name) { this.name = name; }
        public String getDescription() { return description; }
        public void setDescription(String description) { this.description = description; }
        public BigDecimal getBaseCharge() { return baseCharge; }
        public void setBaseCharge(BigDecimal baseCharge) { this.baseCharge = baseCharge; }
        public BigDecimal getEstimatedHours() { return estimatedHours; }
        public void setEstimatedHours(BigDecimal estimatedHours) { this.estimatedHours = estimatedHours; }
        public Boolean getActive() { return active; }
        public void setActive(Boolean active) { this.active = active; }
        public Instant getCreatedAt() { return createdAt; }
        public void setCreatedAt(Instant createdAt) { this.createdAt = createdAt; }
    }
}
