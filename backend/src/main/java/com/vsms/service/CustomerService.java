package com.vsms.service;

import com.vsms.dto.CustomerDTOs.*;
import com.vsms.dto.PageResponse;
import com.vsms.entity.Customer;
import com.vsms.exception.DuplicateResourceException;
import com.vsms.exception.ResourceNotFoundException;
import com.vsms.repository.CustomerRepository;
import com.vsms.repository.VehicleRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class CustomerService {

    private final CustomerRepository customerRepository;
    private final VehicleRepository vehicleRepository;
    private final CodeGenerator codeGenerator;

    public CustomerService(CustomerRepository customerRepository,
                           VehicleRepository vehicleRepository,
                           CodeGenerator codeGenerator) {
        this.customerRepository = customerRepository;
        this.vehicleRepository = vehicleRepository;
        this.codeGenerator = codeGenerator;
    }

    public PageResponse<CustomerResponse> list(String search, Pageable pageable) {
        String normalized = (search == null || search.isBlank()) ? null : search.trim();
        Page<CustomerResponse> page = customerRepository.searchCustomers(normalized, pageable)
                .map(this::toResponse);
        return PageResponse.from(page);
    }

    public CustomerResponse getById(Long id) {
        return toResponse(findEntity(id));
    }

    @Transactional
    public CustomerResponse create(CustomerRequest req) {
        String phone = req.getPhone().trim();
        if (customerRepository.existsByPhone(phone)) {
            throw new DuplicateResourceException("Customer phone already registered: " + phone);
        }
        String email = normalizeEmail(req.getEmail());
        if (email != null && customerRepository.existsByEmail(email)) {
            throw new DuplicateResourceException("Customer email already registered: " + email);
        }

        Customer c = new Customer();
        String code;
        do {
            code = codeGenerator.generate("CUST");
        } while (customerRepository.existsByCustomerCode(code));
        c.setCustomerCode(code);
        c.setFullName(req.getFullName().trim());
        c.setEmail(email);
        c.setPhone(phone);
        c.setAddress(req.getAddress());
        c.setCity(req.getCity());
        c.setState(req.getState());
        c.setPostalCode(req.getPostalCode());
        return toResponse(customerRepository.save(c));
    }

    @Transactional
    public CustomerResponse update(Long id, CustomerRequest req) {
        Customer c = findEntity(id);
        String phone = req.getPhone().trim();
        if (!c.getPhone().equals(phone) && customerRepository.existsByPhone(phone)) {
            throw new DuplicateResourceException("Customer phone already registered: " + phone);
        }
        String email = normalizeEmail(req.getEmail());
        if (email != null && !email.equalsIgnoreCase(c.getEmail()) && customerRepository.existsByEmail(email)) {
            throw new DuplicateResourceException("Customer email already registered: " + email);
        }
        c.setFullName(req.getFullName().trim());
        c.setEmail(email);
        c.setPhone(phone);
        c.setAddress(req.getAddress());
        c.setCity(req.getCity());
        c.setState(req.getState());
        c.setPostalCode(req.getPostalCode());
        return toResponse(customerRepository.save(c));
    }

    @Transactional
    public void delete(Long id) {
        Customer c = findEntity(id);
        customerRepository.delete(c);
    }

    public Customer findEntity(Long id) {
        return customerRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Customer not found with id: " + id));
    }

    private String normalizeEmail(String email) {
        return (email == null || email.isBlank()) ? null : email.trim().toLowerCase();
    }

    public CustomerResponse toResponse(Customer c) {
        CustomerResponse r = new CustomerResponse();
        r.setId(c.getId());
        r.setCustomerCode(c.getCustomerCode());
        r.setFullName(c.getFullName());
        r.setEmail(c.getEmail());
        r.setPhone(c.getPhone());
        r.setAddress(c.getAddress());
        r.setCity(c.getCity());
        r.setState(c.getState());
        r.setPostalCode(c.getPostalCode());
        r.setVehicleCount(vehicleRepository.countByCustomerId(c.getId()));
        r.setCreatedAt(c.getCreatedAt());
        return r;
    }
}
