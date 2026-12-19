package com.vsms.controller;

import com.vsms.dto.ApiResponse;
import com.vsms.dto.PageResponse;
import com.vsms.dto.ServiceCategoryDTOs.*;
import com.vsms.service.ServiceCategoryService;
import jakarta.validation.Valid;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/service-categories")
public class ServiceCategoryController {

    private final ServiceCategoryService categoryService;

    public ServiceCategoryController(ServiceCategoryService categoryService) {
        this.categoryService = categoryService;
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN','RECEPTIONIST','MANAGER','MECHANIC')")
    public ResponseEntity<ApiResponse<PageResponse<ServiceCategoryResponse>>> list(
            @RequestParam(required = false) String search,
            @RequestParam(required = false) Boolean active,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        return ResponseEntity.ok(ApiResponse.ok(
                categoryService.list(search, active, PageRequest.of(page, size, Sort.by(Sort.Direction.ASC, "name")))));
    }

    @GetMapping("/active")
    @PreAuthorize("hasAnyRole('ADMIN','RECEPTIONIST','MANAGER','MECHANIC')")
    public ResponseEntity<ApiResponse<List<ServiceCategoryResponse>>> active() {
        return ResponseEntity.ok(ApiResponse.ok(categoryService.listActive()));
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN','RECEPTIONIST','MANAGER','MECHANIC')")
    public ResponseEntity<ApiResponse<ServiceCategoryResponse>> getById(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.ok(categoryService.getById(id)));
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN','MANAGER')")
    public ResponseEntity<ApiResponse<ServiceCategoryResponse>> create(@Valid @RequestBody ServiceCategoryRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok("Service category created", categoryService.create(request)));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN','MANAGER')")
    public ResponseEntity<ApiResponse<ServiceCategoryResponse>> update(@PathVariable Long id,
                                                                       @Valid @RequestBody ServiceCategoryRequest request) {
        return ResponseEntity.ok(ApiResponse.ok("Service category updated", categoryService.update(id, request)));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<Void>> delete(@PathVariable Long id) {
        categoryService.delete(id);
        return ResponseEntity.ok(ApiResponse.ok("Service category deactivated", null));
    }
}
