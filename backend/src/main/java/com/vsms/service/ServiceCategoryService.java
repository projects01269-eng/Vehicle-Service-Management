package com.vsms.service;

import com.vsms.dto.PageResponse;
import com.vsms.dto.ServiceCategoryDTOs.*;
import com.vsms.entity.ServiceCategory;
import com.vsms.exception.DuplicateResourceException;
import com.vsms.exception.ResourceNotFoundException;
import com.vsms.repository.ServiceCategoryRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class ServiceCategoryService {

    private final ServiceCategoryRepository repository;

    public ServiceCategoryService(ServiceCategoryRepository repository) {
        this.repository = repository;
    }

    public PageResponse<ServiceCategoryResponse> list(String search, Boolean active, Pageable pageable) {
        String normalized = (search == null || search.isBlank()) ? null : search.trim();
        Page<ServiceCategoryResponse> page = repository.searchCategories(normalized, active, pageable)
                .map(this::toResponse);
        return PageResponse.from(page);
    }

    public List<ServiceCategoryResponse> listActive() {
        return repository.findByActiveTrueOrderByNameAsc().stream().map(this::toResponse).toList();
    }

    public ServiceCategoryResponse getById(Long id) {
        return toResponse(findEntity(id));
    }

    @Transactional
    public ServiceCategoryResponse create(ServiceCategoryRequest req) {
        String code = req.getCode().trim().toUpperCase();
        String name = req.getName().trim();
        if (repository.existsByCode(code)) {
            throw new DuplicateResourceException("Service category code already exists: " + code);
        }
        if (repository.existsByName(name)) {
            throw new DuplicateResourceException("Service category name already exists: " + name);
        }
        ServiceCategory sc = new ServiceCategory();
        sc.setCode(code);
        sc.setName(name);
        sc.setDescription(req.getDescription());
        sc.setBaseCharge(req.getBaseCharge());
        sc.setEstimatedHours(req.getEstimatedHours());
        sc.setActive(req.getActive() != null ? req.getActive() : true);
        return toResponse(repository.save(sc));
    }

    @Transactional
    public ServiceCategoryResponse update(Long id, ServiceCategoryRequest req) {
        ServiceCategory sc = findEntity(id);
        String code = req.getCode().trim().toUpperCase();
        String name = req.getName().trim();
        if (!sc.getCode().equalsIgnoreCase(code) && repository.existsByCode(code)) {
            throw new DuplicateResourceException("Service category code already exists: " + code);
        }
        if (!sc.getName().equalsIgnoreCase(name) && repository.existsByName(name)) {
            throw new DuplicateResourceException("Service category name already exists: " + name);
        }
        sc.setCode(code);
        sc.setName(name);
        sc.setDescription(req.getDescription());
        sc.setBaseCharge(req.getBaseCharge());
        sc.setEstimatedHours(req.getEstimatedHours());
        if (req.getActive() != null) {
            sc.setActive(req.getActive());
        }
        return toResponse(repository.save(sc));
    }

    @Transactional
    public void delete(Long id) {
        ServiceCategory sc = findEntity(id);
        sc.setActive(false);
        repository.save(sc);
    }

    public ServiceCategory findEntity(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Service category not found with id: " + id));
    }

    public ServiceCategoryResponse toResponse(ServiceCategory sc) {
        ServiceCategoryResponse r = new ServiceCategoryResponse();
        r.setId(sc.getId());
        r.setCode(sc.getCode());
        r.setName(sc.getName());
        r.setDescription(sc.getDescription());
        r.setBaseCharge(sc.getBaseCharge());
        r.setEstimatedHours(sc.getEstimatedHours());
        r.setActive(sc.getActive());
        r.setCreatedAt(sc.getCreatedAt());
        return r;
    }
}
