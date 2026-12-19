package com.vsms.controller;

import com.vsms.dto.ApiResponse;
import com.vsms.dto.PageResponse;
import com.vsms.dto.SparePartDTOs.*;
import com.vsms.service.SparePartService;
import jakarta.validation.Valid;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/spare-parts")
public class SparePartController {

    private final SparePartService sparePartService;

    public SparePartController(SparePartService sparePartService) {
        this.sparePartService = sparePartService;
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN','MANAGER','MECHANIC','RECEPTIONIST')")
    public ResponseEntity<ApiResponse<PageResponse<SparePartResponse>>> list(
            @RequestParam(required = false) String search,
            @RequestParam(defaultValue = "false") boolean lowStockOnly,
            @RequestParam(required = false) Boolean active,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        return ResponseEntity.ok(ApiResponse.ok(
                sparePartService.list(search, lowStockOnly, active,
                        PageRequest.of(page, size, Sort.by(Sort.Direction.ASC, "name")))));
    }

    @GetMapping("/low-stock")
    @PreAuthorize("hasAnyRole('ADMIN','MANAGER')")
    public ResponseEntity<ApiResponse<List<SparePartResponse>>> lowStock() {
        return ResponseEntity.ok(ApiResponse.ok(sparePartService.listLowStock()));
    }

    @GetMapping("/transactions")
    @PreAuthorize("hasAnyRole('ADMIN','MANAGER')")
    public ResponseEntity<ApiResponse<PageResponse<InventoryTransactionResponse>>> transactions(
            @RequestParam(required = false) Long sparePartId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "15") int size) {
        return ResponseEntity.ok(ApiResponse.ok(
                sparePartService.listTransactions(sparePartId, PageRequest.of(page, size))));
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN','MANAGER','MECHANIC','RECEPTIONIST')")
    public ResponseEntity<ApiResponse<SparePartResponse>> getById(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.ok(sparePartService.getById(id)));
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN','MANAGER')")
    public ResponseEntity<ApiResponse<SparePartResponse>> create(@Valid @RequestBody SparePartRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok("Spare part added", sparePartService.create(request)));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN','MANAGER')")
    public ResponseEntity<ApiResponse<SparePartResponse>> update(@PathVariable Long id,
                                                                 @Valid @RequestBody SparePartRequest request) {
        return ResponseEntity.ok(ApiResponse.ok("Spare part updated", sparePartService.update(id, request)));
    }

    @PostMapping("/{id}/adjust-stock")
    @PreAuthorize("hasAnyRole('ADMIN','MANAGER')")
    public ResponseEntity<ApiResponse<SparePartResponse>> adjustStock(@PathVariable Long id,
                                                                      @Valid @RequestBody StockAdjustmentRequest request) {
        return ResponseEntity.ok(ApiResponse.ok("Inventory stock adjusted", sparePartService.adjustStock(id, request)));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<Void>> delete(@PathVariable Long id) {
        sparePartService.delete(id);
        return ResponseEntity.ok(ApiResponse.ok("Spare part deactivated", null));
    }
}
