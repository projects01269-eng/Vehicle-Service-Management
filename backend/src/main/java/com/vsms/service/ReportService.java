package com.vsms.service;

import com.vsms.dto.ReportDTOs.*;
import com.vsms.entity.ServiceBooking;
import com.vsms.entity.enums.PaymentStatus;
import com.vsms.entity.enums.ServiceStatus;
import com.vsms.repository.*;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
public class ReportService {

    private final CustomerRepository customerRepository;
    private final VehicleRepository vehicleRepository;
    private final EmployeeRepository employeeRepository;
    private final ServiceBookingRepository bookingRepository;
    private final JobCardRepository jobCardRepository;
    private final SparePartRepository sparePartRepository;
    private final InvoiceRepository invoiceRepository;
    private final PaymentRepository paymentRepository;
    private final SparePartService sparePartService;

    public ReportService(CustomerRepository customerRepository,
                         VehicleRepository vehicleRepository,
                         EmployeeRepository employeeRepository,
                         ServiceBookingRepository bookingRepository,
                         JobCardRepository jobCardRepository,
                         SparePartRepository sparePartRepository,
                         InvoiceRepository invoiceRepository,
                         PaymentRepository paymentRepository,
                         SparePartService sparePartService) {
        this.customerRepository = customerRepository;
        this.vehicleRepository = vehicleRepository;
        this.employeeRepository = employeeRepository;
        this.bookingRepository = bookingRepository;
        this.jobCardRepository = jobCardRepository;
        this.sparePartRepository = sparePartRepository;
        this.invoiceRepository = invoiceRepository;
        this.paymentRepository = paymentRepository;
        this.sparePartService = sparePartService;
    }

    public DashboardSummary getDashboardSummary() {
        DashboardSummary s = new DashboardSummary();
        LocalDate today = LocalDate.now(ZoneOffset.UTC);
        Instant startOfDay = today.atStartOfDay(ZoneOffset.UTC).toInstant();
        Instant endOfDay = today.plusDays(1).atStartOfDay(ZoneOffset.UTC).toInstant();
        Instant startOfMonth = today.withDayOfMonth(1).atStartOfDay(ZoneOffset.UTC).toInstant();

        s.setTotalCustomers(customerRepository.count());
        s.setTotalVehicles(vehicleRepository.count());
        s.setActiveEmployees(employeeRepository.countByActiveTrue());
        s.setPendingBookings(bookingRepository.countByStatus(ServiceStatus.PENDING));
        s.setAssignedBookings(bookingRepository.countByStatus(ServiceStatus.ASSIGNED));
        s.setInProgressJobs(jobCardRepository.countByStatus(ServiceStatus.IN_PROGRESS));
        s.setCompletedJobs(jobCardRepository.countByStatus(ServiceStatus.COMPLETED));
        s.setDeliveredJobs(jobCardRepository.countByStatus(ServiceStatus.DELIVERED));
        s.setTodayBookings(bookingRepository.countByBookingDate(today));
        s.setLowStockPartsCount(sparePartRepository.countLowStockParts());
        s.setUnpaidInvoicesCount(invoiceRepository.countByPaymentStatus(PaymentStatus.UNPAID)
                + invoiceRepository.countByPaymentStatus(PaymentStatus.PARTIAL));

        BigDecimal todayRev = paymentRepository.sumPaymentsBetween(startOfDay, endOfDay);
        BigDecimal monthRev = paymentRepository.sumPaymentsBetween(startOfMonth, endOfDay);
        BigDecimal outstanding = invoiceRepository.sumOutstandingAmount();

        s.setTodayRevenue(todayRev != null ? todayRev : BigDecimal.ZERO);
        s.setMonthRevenue(monthRev != null ? monthRev : BigDecimal.ZERO);
        s.setOutstandingAmount(outstanding != null ? outstanding : BigDecimal.ZERO);
        return s;
    }

    public PeriodReportResponse getPeriodReport(String period) {
        LocalDate today = LocalDate.now(ZoneOffset.UTC);
        String normalized = period == null ? "MONTHLY" : period.trim().toUpperCase();
        LocalDate startDate = switch (normalized) {
            case "DAILY" -> today;
            case "WEEKLY" -> today.minusDays(6);
            default -> {
                normalized = "MONTHLY";
                yield today.minusDays(29);
            }
        };
        Instant startInstant = startDate.atStartOfDay(ZoneOffset.UTC).toInstant();
        Instant endInstant = today.plusDays(1).atStartOfDay(ZoneOffset.UTC).toInstant();

        PeriodReportResponse report = new PeriodReportResponse();
        report.setPeriod(normalized);
        report.setStartDate(startDate);
        report.setEndDate(today);
        report.setTotalBookings(bookingRepository.countByBookingDateBetween(startDate, today));
        report.setCompletedBookings(bookingRepository.countByBookingDateBetweenAndStatus(startDate, today, ServiceStatus.COMPLETED));
        report.setDeliveredBookings(bookingRepository.countByBookingDateBetweenAndStatus(startDate, today, ServiceStatus.DELIVERED));

        BigDecimal invoiced = invoiceRepository.sumTotalAmountBetween(startInstant, endInstant);
        BigDecimal collected = paymentRepository.sumPaymentsBetween(startInstant, endInstant);
        report.setInvoicedTotal(invoiced != null ? invoiced : BigDecimal.ZERO);
        report.setCollectedTotal(collected != null ? collected : BigDecimal.ZERO);

        Map<String, Long> breakdown = new LinkedHashMap<>();
        for (ServiceStatus status : ServiceStatus.values()) {
            breakdown.put(status.name(), bookingRepository.countByBookingDateBetweenAndStatus(startDate, today, status));
        }
        report.setStatusBreakdown(breakdown);
        report.setLowStockParts(sparePartService.listLowStock());
        return report;
    }

    public List<ServiceHistoryItem> getVehicleServiceHistory(Long vehicleId) {
        List<ServiceBooking> bookings = bookingRepository.findByVehicleIdOrderByBookingDateDescCreatedAtDesc(vehicleId);
        return bookings.stream().map(b -> {
            ServiceHistoryItem item = new ServiceHistoryItem();
            item.setBookingId(b.getId());
            item.setBookingCode(b.getBookingCode());
            item.setBookingDate(b.getBookingDate());
            item.setServiceCategoryName(b.getServiceCategory().getName());
            item.setComplaintDescription(b.getComplaintDescription());
            item.setMechanicName(b.getAssignedMechanic() != null ? b.getAssignedMechanic().getFullName() : null);
            item.setStatus(b.getStatus().name());
            item.setOdometerReading(b.getOdometerReading());
            jobCardRepository.findByBookingId(b.getId()).ifPresent(jc -> {
                item.setJobCardNumber(jc.getJobCardNumber());
                item.setWorkPerformed(jc.getWorkPerformed());
                invoiceRepository.findByJobCardId(jc.getId()).ifPresent(inv -> {
                    item.setInvoiceTotal(inv.getTotalAmount());
                    item.setPaymentStatus(inv.getPaymentStatus().name());
                });
            });
            return item;
        }).toList();
    }
}
