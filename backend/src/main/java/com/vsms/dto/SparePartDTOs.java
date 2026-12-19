package com.vsms.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.time.Instant;

public class SparePartDTOs {

    public static class SparePartRequest {
        @NotBlank(message = "Part code is required")
        private String partCode;

        @NotBlank(message = "Part name is required")
        private String name;

        private String brand;
        private String category;

        @NotNull(message = "Unit price is required")
        @DecimalMin(value = "0.00", message = "Unit price cannot be negative")
        private BigDecimal unitPrice;

        @NotNull(message = "Stock quantity is required")
        @Min(value = 0, message = "Stock quantity cannot be negative")
        private Integer stockQuantity;

        @NotNull(message = "Reorder level is required")
        @Min(value = 0, message = "Reorder level cannot be negative")
        private Integer reorderLevel;

        private String supplierName;
        private String locationBin;
        private Boolean active = true;

        public String getPartCode() { return partCode; }
        public void setPartCode(String partCode) { this.partCode = partCode; }
        public String getName() { return name; }
        public void setName(String name) { this.name = name; }
        public String getBrand() { return brand; }
        public void setBrand(String brand) { this.brand = brand; }
        public String getCategory() { return category; }
        public void setCategory(String category) { this.category = category; }
        public BigDecimal getUnitPrice() { return unitPrice; }
        public void setUnitPrice(BigDecimal unitPrice) { this.unitPrice = unitPrice; }
        public Integer getStockQuantity() { return stockQuantity; }
        public void setStockQuantity(Integer stockQuantity) { this.stockQuantity = stockQuantity; }
        public Integer getReorderLevel() { return reorderLevel; }
        public void setReorderLevel(Integer reorderLevel) { this.reorderLevel = reorderLevel; }
        public String getSupplierName() { return supplierName; }
        public void setSupplierName(String supplierName) { this.supplierName = supplierName; }
        public String getLocationBin() { return locationBin; }
        public void setLocationBin(String locationBin) { this.locationBin = locationBin; }
        public Boolean getActive() { return active; }
        public void setActive(Boolean active) { this.active = active; }
    }

    public static class StockAdjustmentRequest {
        @NotBlank(message = "Transaction type is required")
        private String transactionType;

        @NotNull(message = "Quantity is required")
        @Min(value = 1, message = "Quantity must be at least 1")
        private Integer quantity;

        private String referenceNote;

        public String getTransactionType() { return transactionType; }
        public void setTransactionType(String transactionType) { this.transactionType = transactionType; }
        public Integer getQuantity() { return quantity; }
        public void setQuantity(Integer quantity) { this.quantity = quantity; }
        public String getReferenceNote() { return referenceNote; }
        public void setReferenceNote(String referenceNote) { this.referenceNote = referenceNote; }
    }

    public static class SparePartResponse {
        private Long id;
        private String partCode;
        private String name;
        private String brand;
        private String category;
        private BigDecimal unitPrice;
        private Integer stockQuantity;
        private Integer reorderLevel;
        private boolean lowStock;
        private String supplierName;
        private String locationBin;
        private Boolean active;
        private Instant createdAt;

        public Long getId() { return id; }
        public void setId(Long id) { this.id = id; }
        public String getPartCode() { return partCode; }
        public void setPartCode(String partCode) { this.partCode = partCode; }
        public String getName() { return name; }
        public void setName(String name) { this.name = name; }
        public String getBrand() { return brand; }
        public void setBrand(String brand) { this.brand = brand; }
        public String getCategory() { return category; }
        public void setCategory(String category) { this.category = category; }
        public BigDecimal getUnitPrice() { return unitPrice; }
        public void setUnitPrice(BigDecimal unitPrice) { this.unitPrice = unitPrice; }
        public Integer getStockQuantity() { return stockQuantity; }
        public void setStockQuantity(Integer stockQuantity) { this.stockQuantity = stockQuantity; }
        public Integer getReorderLevel() { return reorderLevel; }
        public void setReorderLevel(Integer reorderLevel) { this.reorderLevel = reorderLevel; }
        public boolean isLowStock() { return lowStock; }
        public void setLowStock(boolean lowStock) { this.lowStock = lowStock; }
        public String getSupplierName() { return supplierName; }
        public void setSupplierName(String supplierName) { this.supplierName = supplierName; }
        public String getLocationBin() { return locationBin; }
        public void setLocationBin(String locationBin) { this.locationBin = locationBin; }
        public Boolean getActive() { return active; }
        public void setActive(Boolean active) { this.active = active; }
        public Instant getCreatedAt() { return createdAt; }
        public void setCreatedAt(Instant createdAt) { this.createdAt = createdAt; }
    }

    public static class InventoryTransactionResponse {
        private Long id;
        private Long sparePartId;
        private String partCode;
        private String partName;
        private Long jobCardId;
        private String jobCardNumber;
        private String transactionType;
        private Integer quantity;
        private Integer quantityBefore;
        private Integer quantityAfter;
        private String referenceNote;
        private String performedBy;
        private Instant createdAt;

        public Long getId() { return id; }
        public void setId(Long id) { this.id = id; }
        public Long getSparePartId() { return sparePartId; }
        public void setSparePartId(Long sparePartId) { this.sparePartId = sparePartId; }
        public String getPartCode() { return partCode; }
        public void setPartCode(String partCode) { this.partCode = partCode; }
        public String getPartName() { return partName; }
        public void setPartName(String partName) { this.partName = partName; }
        public Long getJobCardId() { return jobCardId; }
        public void setJobCardId(Long jobCardId) { this.jobCardId = jobCardId; }
        public String getJobCardNumber() { return jobCardNumber; }
        public void setJobCardNumber(String jobCardNumber) { this.jobCardNumber = jobCardNumber; }
        public String getTransactionType() { return transactionType; }
        public void setTransactionType(String transactionType) { this.transactionType = transactionType; }
        public Integer getQuantity() { return quantity; }
        public void setQuantity(Integer quantity) { this.quantity = quantity; }
        public Integer getQuantityBefore() { return quantityBefore; }
        public void setQuantityBefore(Integer quantityBefore) { this.quantityBefore = quantityBefore; }
        public Integer getQuantityAfter() { return quantityAfter; }
        public void setQuantityAfter(Integer quantityAfter) { this.quantityAfter = quantityAfter; }
        public String getReferenceNote() { return referenceNote; }
        public void setReferenceNote(String referenceNote) { this.referenceNote = referenceNote; }
        public String getPerformedBy() { return performedBy; }
        public void setPerformedBy(String performedBy) { this.performedBy = performedBy; }
        public Instant getCreatedAt() { return createdAt; }
        public void setCreatedAt(Instant createdAt) { this.createdAt = createdAt; }
    }
}
