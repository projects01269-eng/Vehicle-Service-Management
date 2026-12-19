package com.vsms.service;

import com.vsms.dto.PageResponse;
import com.vsms.dto.SparePartDTOs.*;
import com.vsms.entity.InventoryTransaction;
import com.vsms.entity.JobCard;
import com.vsms.entity.SparePart;
import com.vsms.entity.User;
import com.vsms.entity.enums.InventoryTransactionType;
import com.vsms.exception.BadRequestException;
import com.vsms.exception.DuplicateResourceException;
import com.vsms.exception.InsufficientStockException;
import com.vsms.exception.ResourceNotFoundException;
import com.vsms.repository.InventoryTransactionRepository;
import com.vsms.repository.SparePartRepository;
import com.vsms.repository.UserRepository;
import com.vsms.security.SecurityUtils;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class SparePartService {

    private final SparePartRepository sparePartRepository;
    private final InventoryTransactionRepository transactionRepository;
    private final UserRepository userRepository;

    public SparePartService(SparePartRepository sparePartRepository,
                            InventoryTransactionRepository transactionRepository,
                            UserRepository userRepository) {
        this.sparePartRepository = sparePartRepository;
        this.transactionRepository = transactionRepository;
        this.userRepository = userRepository;
    }

    public PageResponse<SparePartResponse> list(String search, boolean lowStockOnly, Boolean active, Pageable pageable) {
        String normalized = (search == null || search.isBlank()) ? null : search.trim();
        Page<SparePartResponse> page = sparePartRepository.searchParts(normalized, lowStockOnly, active, pageable)
                .map(this::toResponse);
        return PageResponse.from(page);
    }

    public List<SparePartResponse> listLowStock() {
        return sparePartRepository.findLowStockParts().stream().map(this::toResponse).toList();
    }

    public PageResponse<InventoryTransactionResponse> listTransactions(Long sparePartId, Pageable pageable) {
        Page<InventoryTransactionResponse> page = transactionRepository.findByFilter(sparePartId, pageable)
                .map(this::toTransactionResponse);
        return PageResponse.from(page);
    }

    public SparePartResponse getById(Long id) {
        return toResponse(findEntity(id));
    }

    @Transactional
    public SparePartResponse create(SparePartRequest req) {
        String code = req.getPartCode().trim().toUpperCase();
        if (sparePartRepository.existsByPartCode(code)) {
            throw new DuplicateResourceException("Part code already exists: " + code);
        }
        SparePart p = new SparePart();
        p.setPartCode(code);
        p.setName(req.getName().trim());
        p.setBrand(req.getBrand());
        p.setCategory(req.getCategory());
        p.setUnitPrice(req.getUnitPrice());
        p.setStockQuantity(req.getStockQuantity());
        p.setReorderLevel(req.getReorderLevel());
        p.setSupplierName(req.getSupplierName());
        p.setLocationBin(req.getLocationBin());
        p.setActive(req.getActive() != null ? req.getActive() : true);
        SparePart saved = sparePartRepository.save(p);

        if (saved.getStockQuantity() > 0) {
            recordTransaction(saved, null, InventoryTransactionType.STOCK_IN,
                    saved.getStockQuantity(), 0, saved.getStockQuantity(), "Initial stock");
        }
        return toResponse(saved);
    }

    @Transactional
    public SparePartResponse update(Long id, SparePartRequest req) {
        SparePart p = findEntity(id);
        String code = req.getPartCode().trim().toUpperCase();
        if (!p.getPartCode().equalsIgnoreCase(code) && sparePartRepository.existsByPartCode(code)) {
            throw new DuplicateResourceException("Part code already exists: " + code);
        }
        p.setPartCode(code);
        p.setName(req.getName().trim());
        p.setBrand(req.getBrand());
        p.setCategory(req.getCategory());
        p.setUnitPrice(req.getUnitPrice());
        p.setReorderLevel(req.getReorderLevel());
        p.setSupplierName(req.getSupplierName());
        p.setLocationBin(req.getLocationBin());
        if (req.getActive() != null) {
            p.setActive(req.getActive());
        }
        return toResponse(sparePartRepository.save(p));
    }

    @Transactional
    public SparePartResponse adjustStock(Long id, StockAdjustmentRequest req) {
        SparePart p = findEntity(id);
        InventoryTransactionType type;
        try {
            type = InventoryTransactionType.valueOf(req.getTransactionType().trim().toUpperCase());
        } catch (IllegalArgumentException ex) {
            throw new BadRequestException("Invalid transaction type: " + req.getTransactionType());
        }

        int before = p.getStockQuantity();
        int qty = req.getQuantity();
        int after;

        if (type == InventoryTransactionType.STOCK_IN || type == InventoryTransactionType.RETURN) {
            after = before + qty;
        } else if (type == InventoryTransactionType.STOCK_OUT) {
            if (before < qty) {
                throw new InsufficientStockException("Insufficient stock for part " + p.getPartCode() +
                        ". Available: " + before + ", Requested: " + qty);
            }
            after = before - qty;
        } else {
            // ADJUSTMENT sets exact quantity if needed, or deducts? Here treat as setting exact new level (>=0)
            after = qty;
        }

        p.setStockQuantity(after);
        SparePart saved = sparePartRepository.save(p);
        recordTransaction(saved, null, type, qty, before, after, req.getReferenceNote());
        return toResponse(saved);
    }

    @Transactional
    public void deductForJobCard(SparePart part, JobCard jobCard, int quantity) {
        int before = part.getStockQuantity();
        if (before < quantity) {
            throw new InsufficientStockException("Insufficient stock for " + part.getName() +
                    " (" + part.getPartCode() + "). Available: " + before + ", Requested: " + quantity);
        }
        int after = before - quantity;
        part.setStockQuantity(after);
        sparePartRepository.save(part);
        recordTransaction(part, jobCard, InventoryTransactionType.STOCK_OUT, quantity, before, after,
                "Used on Job Card " + jobCard.getJobCardNumber());
    }

    @Transactional
    public void returnFromJobCard(SparePart part, JobCard jobCard, int quantity) {
        int before = part.getStockQuantity();
        int after = before + quantity;
        part.setStockQuantity(after);
        sparePartRepository.save(part);
        recordTransaction(part, jobCard, InventoryTransactionType.RETURN, quantity, before, after,
                "Removed from Job Card " + jobCard.getJobCardNumber());
    }

    @Transactional
    public void delete(Long id) {
        SparePart p = findEntity(id);
        p.setActive(false);
        sparePartRepository.save(p);
    }

    private void recordTransaction(SparePart part, JobCard jobCard, InventoryTransactionType type,
                                   int quantity, int before, int after, String note) {
        InventoryTransaction tx = new InventoryTransaction();
        tx.setSparePart(part);
        tx.setJobCard(jobCard);
        tx.setTransactionType(type);
        tx.setQuantity(quantity);
        tx.setQuantityBefore(before);
        tx.setQuantityAfter(after);
        tx.setReferenceNote(note);
        Long userId = SecurityUtils.getCurrentUserId();
        if (userId != null) {
            User user = userRepository.findById(userId).orElse(null);
            tx.setPerformedByUser(user);
        }
        transactionRepository.save(tx);
    }

    public SparePart findEntity(Long id) {
        return sparePartRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Spare part not found with id: " + id));
    }

    public SparePartResponse toResponse(SparePart p) {
        SparePartResponse r = new SparePartResponse();
        r.setId(p.getId());
        r.setPartCode(p.getPartCode());
        r.setName(p.getName());
        r.setBrand(p.getBrand());
        r.setCategory(p.getCategory());
        r.setUnitPrice(p.getUnitPrice());
        r.setStockQuantity(p.getStockQuantity());
        r.setReorderLevel(p.getReorderLevel());
        r.setLowStock(p.getStockQuantity() <= p.getReorderLevel());
        r.setSupplierName(p.getSupplierName());
        r.setLocationBin(p.getLocationBin());
        r.setActive(p.getActive());
        r.setCreatedAt(p.getCreatedAt());
        return r;
    }

    private InventoryTransactionResponse toTransactionResponse(InventoryTransaction t) {
        InventoryTransactionResponse r = new InventoryTransactionResponse();
        r.setId(t.getId());
        r.setSparePartId(t.getSparePart().getId());
        r.setPartCode(t.getSparePart().getPartCode());
        r.setPartName(t.getSparePart().getName());
        if (t.getJobCard() != null) {
            r.setJobCardId(t.getJobCard().getId());
            r.setJobCardNumber(t.getJobCard().getJobCardNumber());
        }
        r.setTransactionType(t.getTransactionType().name());
        r.setQuantity(t.getQuantity());
        r.setQuantityBefore(t.getQuantityBefore());
        r.setQuantityAfter(t.getQuantityAfter());
        r.setReferenceNote(t.getReferenceNote());
        r.setPerformedBy(t.getPerformedByUser() != null ? t.getPerformedByUser().getFullName() : "System");
        r.setCreatedAt(t.getCreatedAt());
        return r;
    }
}
