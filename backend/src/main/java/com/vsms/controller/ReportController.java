package com.vsms.controller;

import com.vsms.dto.ApiResponse;
import com.vsms.dto.ReportDTOs.*;
import com.vsms.service.ReportService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/reports")
public class ReportController {

    private final ReportService reportService;

    public ReportController(ReportService reportService) {
        this.reportService = reportService;
    }

    @GetMapping("/dashboard")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<DashboardSummary>> dashboard() {
        return ResponseEntity.ok(ApiResponse.ok(reportService.getDashboardSummary()));
    }

    @GetMapping("/summary")
    @PreAuthorize("hasAnyRole('ADMIN','MANAGER')")
    public ResponseEntity<ApiResponse<PeriodReportResponse>> periodReport(
            @RequestParam(defaultValue = "MONTHLY") String period) {
        return ResponseEntity.ok(ApiResponse.ok(reportService.getPeriodReport(period)));
    }

    @GetMapping("/vehicle-history/{vehicleId}")
    @PreAuthorize("hasAnyRole('ADMIN','RECEPTIONIST','MANAGER','MECHANIC')")
    public ResponseEntity<ApiResponse<List<ServiceHistoryItem>>> vehicleHistory(@PathVariable Long vehicleId) {
        return ResponseEntity.ok(ApiResponse.ok(reportService.getVehicleServiceHistory(vehicleId)));
    }
}
