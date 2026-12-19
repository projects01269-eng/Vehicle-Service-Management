package com.vsms.controller;

import com.vsms.dto.ApiResponse;
import com.vsms.dto.BookingDTOs.*;
import com.vsms.dto.PageResponse;
import com.vsms.service.ServiceBookingService;
import jakarta.validation.Valid;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;

@RestController
@RequestMapping("/api/bookings")
public class ServiceBookingController {

    private final ServiceBookingService bookingService;

    public ServiceBookingController(ServiceBookingService bookingService) {
        this.bookingService = bookingService;
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN','RECEPTIONIST','MANAGER','MECHANIC')")
    public ResponseEntity<ApiResponse<PageResponse<BookingResponse>>> list(
            @RequestParam(required = false) String search,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) Long mechanicId,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        return ResponseEntity.ok(ApiResponse.ok(
                bookingService.list(search, status, mechanicId, date,
                        PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "id")))));
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN','RECEPTIONIST','MANAGER','MECHANIC')")
    public ResponseEntity<ApiResponse<BookingResponse>> getById(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.ok(bookingService.getById(id)));
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN','RECEPTIONIST')")
    public ResponseEntity<ApiResponse<BookingResponse>> create(@Valid @RequestBody BookingRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok("Service booking created", bookingService.create(request)));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN','RECEPTIONIST')")
    public ResponseEntity<ApiResponse<BookingResponse>> update(@PathVariable Long id,
                                                               @Valid @RequestBody BookingRequest request) {
        return ResponseEntity.ok(ApiResponse.ok("Service booking updated", bookingService.update(id, request)));
    }

    @PatchMapping("/{id}/assign")
    @PreAuthorize("hasAnyRole('ADMIN','RECEPTIONIST','MANAGER')")
    public ResponseEntity<ApiResponse<BookingResponse>> assign(@PathVariable Long id,
                                                               @Valid @RequestBody AssignMechanicRequest request) {
        return ResponseEntity.ok(ApiResponse.ok("Mechanic assigned",
                bookingService.assignMechanic(id, request.getMechanicId())));
    }

    @PatchMapping("/{id}/status")
    @PreAuthorize("hasAnyRole('ADMIN','RECEPTIONIST','MECHANIC','MANAGER')")
    public ResponseEntity<ApiResponse<BookingResponse>> updateStatus(@PathVariable Long id,
                                                                     @Valid @RequestBody StatusUpdateRequest request) {
        return ResponseEntity.ok(ApiResponse.ok("Booking status updated",
                bookingService.updateStatus(id, request.getStatus())));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN','RECEPTIONIST')")
    public ResponseEntity<ApiResponse<Void>> delete(@PathVariable Long id) {
        bookingService.delete(id);
        return ResponseEntity.ok(ApiResponse.ok("Booking deleted", null));
    }
}
