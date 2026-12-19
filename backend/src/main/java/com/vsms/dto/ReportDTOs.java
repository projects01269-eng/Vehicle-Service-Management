package com.vsms.dto;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

public class ReportDTOs {

    public static class DashboardSummary {
        private long totalCustomers;
        private long totalVehicles;
        private long activeEmployees;
        private long pendingBookings;
        private long assignedBookings;
        private long inProgressJobs;
        private long completedJobs;
        private long deliveredJobs;
        private long todayBookings;
        private long lowStockPartsCount;
        private long unpaidInvoicesCount;
        private BigDecimal todayRevenue;
        private BigDecimal monthRevenue;
        private BigDecimal outstandingAmount;

        public long getTotalCustomers() { return totalCustomers; }
        public void setTotalCustomers(long totalCustomers) { this.totalCustomers = totalCustomers; }
        public long getTotalVehicles() { return totalVehicles; }
        public void setTotalVehicles(long totalVehicles) { this.totalVehicles = totalVehicles; }
        public long getActiveEmployees() { return activeEmployees; }
        public void setActiveEmployees(long activeEmployees) { this.activeEmployees = activeEmployees; }
        public long getPendingBookings() { return pendingBookings; }
        public void setPendingBookings(long pendingBookings) { this.pendingBookings = pendingBookings; }
        public long getAssignedBookings() { return assignedBookings; }
        public void setAssignedBookings(long assignedBookings) { this.assignedBookings = assignedBookings; }
        public long getInProgressJobs() { return inProgressJobs; }
        public void setInProgressJobs(long inProgressJobs) { this.inProgressJobs = inProgressJobs; }
        public long getCompletedJobs() { return completedJobs; }
        public void setCompletedJobs(long completedJobs) { this.completedJobs = completedJobs; }
        public long getDeliveredJobs() { return deliveredJobs; }
        public void setDeliveredJobs(long deliveredJobs) { this.deliveredJobs = deliveredJobs; }
        public long getTodayBookings() { return todayBookings; }
        public void setTodayBookings(long todayBookings) { this.todayBookings = todayBookings; }
        public long getLowStockPartsCount() { return lowStockPartsCount; }
        public void setLowStockPartsCount(long lowStockPartsCount) { this.lowStockPartsCount = lowStockPartsCount; }
        public long getUnpaidInvoicesCount() { return unpaidInvoicesCount; }
        public void setUnpaidInvoicesCount(long unpaidInvoicesCount) { this.unpaidInvoicesCount = unpaidInvoicesCount; }
        public BigDecimal getTodayRevenue() { return todayRevenue; }
        public void setTodayRevenue(BigDecimal todayRevenue) { this.todayRevenue = todayRevenue; }
        public BigDecimal getMonthRevenue() { return monthRevenue; }
        public void setMonthRevenue(BigDecimal monthRevenue) { this.monthRevenue = monthRevenue; }
        public BigDecimal getOutstandingAmount() { return outstandingAmount; }
        public void setOutstandingAmount(BigDecimal outstandingAmount) { this.outstandingAmount = outstandingAmount; }
    }

    public static class PeriodReportResponse {
        private String period;
        private LocalDate startDate;
        private LocalDate endDate;
        private long totalBookings;
        private long completedBookings;
        private long deliveredBookings;
        private BigDecimal invoicedTotal;
        private BigDecimal collectedTotal;
        private Map<String, Long> statusBreakdown;
        private List<SparePartDTOs.SparePartResponse> lowStockParts;

        public String getPeriod() { return period; }
        public void setPeriod(String period) { this.period = period; }
        public LocalDate getStartDate() { return startDate; }
        public void setStartDate(LocalDate startDate) { this.startDate = startDate; }
        public LocalDate getEndDate() { return endDate; }
        public void setEndDate(LocalDate endDate) { this.endDate = endDate; }
        public long getTotalBookings() { return totalBookings; }
        public void setTotalBookings(long totalBookings) { this.totalBookings = totalBookings; }
        public long getCompletedBookings() { return completedBookings; }
        public void setCompletedBookings(long completedBookings) { this.completedBookings = completedBookings; }
        public long getDeliveredBookings() { return deliveredBookings; }
        public void setDeliveredBookings(long deliveredBookings) { this.deliveredBookings = deliveredBookings; }
        public BigDecimal getInvoicedTotal() { return invoicedTotal; }
        public void setInvoicedTotal(BigDecimal invoicedTotal) { this.invoicedTotal = invoicedTotal; }
        public BigDecimal getCollectedTotal() { return collectedTotal; }
        public void setCollectedTotal(BigDecimal collectedTotal) { this.collectedTotal = collectedTotal; }
        public Map<String, Long> getStatusBreakdown() { return statusBreakdown; }
        public void setStatusBreakdown(Map<String, Long> statusBreakdown) { this.statusBreakdown = statusBreakdown; }
        public List<SparePartDTOs.SparePartResponse> getLowStockParts() { return lowStockParts; }
        public void setLowStockParts(List<SparePartDTOs.SparePartResponse> lowStockParts) { this.lowStockParts = lowStockParts; }
    }

    public static class ServiceHistoryItem {
        private Long bookingId;
        private String bookingCode;
        private LocalDate bookingDate;
        private String serviceCategoryName;
        private String complaintDescription;
        private String mechanicName;
        private String status;
        private Integer odometerReading;
        private String jobCardNumber;
        private String workPerformed;
        private BigDecimal invoiceTotal;
        private String paymentStatus;

        public Long getBookingId() { return bookingId; }
        public void setBookingId(Long bookingId) { this.bookingId = bookingId; }
        public String getBookingCode() { return bookingCode; }
        public void setBookingCode(String bookingCode) { this.bookingCode = bookingCode; }
        public LocalDate getBookingDate() { return bookingDate; }
        public void setBookingDate(LocalDate bookingDate) { this.bookingDate = bookingDate; }
        public String getServiceCategoryName() { return serviceCategoryName; }
        public void setServiceCategoryName(String serviceCategoryName) { this.serviceCategoryName = serviceCategoryName; }
        public String getComplaintDescription() { return complaintDescription; }
        public void setComplaintDescription(String complaintDescription) { this.complaintDescription = complaintDescription; }
        public String getMechanicName() { return mechanicName; }
        public void setMechanicName(String mechanicName) { this.mechanicName = mechanicName; }
        public String getStatus() { return status; }
        public void setStatus(String status) { this.status = status; }
        public Integer getOdometerReading() { return odometerReading; }
        public void setOdometerReading(Integer odometerReading) { this.odometerReading = odometerReading; }
        public String getJobCardNumber() { return jobCardNumber; }
        public void setJobCardNumber(String jobCardNumber) { this.jobCardNumber = jobCardNumber; }
        public String getWorkPerformed() { return workPerformed; }
        public void setWorkPerformed(String workPerformed) { this.workPerformed = workPerformed; }
        public BigDecimal getInvoiceTotal() { return invoiceTotal; }
        public void setInvoiceTotal(BigDecimal invoiceTotal) { this.invoiceTotal = invoiceTotal; }
        public String getPaymentStatus() { return paymentStatus; }
        public void setPaymentStatus(String paymentStatus) { this.paymentStatus = paymentStatus; }
    }
}
