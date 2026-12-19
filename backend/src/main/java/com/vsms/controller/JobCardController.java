package com.vsms.controller;

import com.vsms.dto.ApiResponse;
import com.vsms.dto.JobCardDTOs.*;
import com.vsms.dto.PageResponse;
import com.vsms.service.JobCardService;
import jakarta.validation.Valid;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/job-cards")
public class JobCardController {

    private final JobCardService jobCardService;

    public JobCardController(JobCardService jobCardService) {
        this.jobCardService = jobCardService;
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN','MECHANIC','RECEPTIONIST','MANAGER')")
    public ResponseEntity<ApiResponse<PageResponse<JobCardResponse>>> list(
            @RequestParam(required = false) String search,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) Long mechanicId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        return ResponseEntity.ok(ApiResponse.ok(
                jobCardService.list(search, status, mechanicId,
                        PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "id")))));
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN','MECHANIC','RECEPTIONIST','MANAGER')")
    public ResponseEntity<ApiResponse<JobCardResponse>> getById(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.ok(jobCardService.getById(id)));
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN','RECEPTIONIST','MANAGER')")
    public ResponseEntity<ApiResponse<JobCardResponse>> create(@Valid @RequestBody CreateJobCardRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok("Job card created", jobCardService.create(request)));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN','MECHANIC','RECEPTIONIST','MANAGER')")
    public ResponseEntity<ApiResponse<JobCardResponse>> update(@PathVariable Long id,
                                                               @Valid @RequestBody UpdateJobCardRequest request) {
        return ResponseEntity.ok(ApiResponse.ok("Job card updated", jobCardService.update(id, request)));
    }

    @PostMapping("/{id}/parts")
    @PreAuthorize("hasAnyRole('ADMIN','MECHANIC','MANAGER')")
    public ResponseEntity<ApiResponse<JobCardResponse>> addPart(@PathVariable Long id,
                                                                @Valid @RequestBody AddPartRequest request) {
        return ResponseEntity.ok(ApiResponse.ok("Spare part added and inventory updated",
                jobCardService.addPart(id, request)));
    }

    @DeleteMapping("/{id}/parts/{partItemId}")
    @PreAuthorize("hasAnyRole('ADMIN','MECHANIC','MANAGER')")
    public ResponseEntity<ApiResponse<JobCardResponse>> removePart(@PathVariable Long id,
                                                                   @PathVariable Long partItemId) {
        return ResponseEntity.ok(ApiResponse.ok("Spare part removed and stock restored",
                jobCardService.removePart(id, partItemId)));
    }
}
