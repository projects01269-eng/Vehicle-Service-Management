package com.vsms.service;

import com.vsms.dto.EmployeeDTOs.*;
import com.vsms.dto.PageResponse;
import com.vsms.entity.Employee;
import com.vsms.entity.User;
import com.vsms.exception.DuplicateResourceException;
import com.vsms.exception.ResourceNotFoundException;
import com.vsms.repository.EmployeeRepository;
import com.vsms.repository.UserRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class EmployeeService {

    private final EmployeeRepository employeeRepository;
    private final UserRepository userRepository;
    private final CodeGenerator codeGenerator;

    public EmployeeService(EmployeeRepository employeeRepository,
                           UserRepository userRepository,
                           CodeGenerator codeGenerator) {
        this.employeeRepository = employeeRepository;
        this.userRepository = userRepository;
        this.codeGenerator = codeGenerator;
    }

    public PageResponse<EmployeeResponse> list(String search, Boolean active, Pageable pageable) {
        String normalized = (search == null || search.isBlank()) ? null : search.trim();
        Page<EmployeeResponse> page = employeeRepository.searchEmployees(normalized, active, pageable)
                .map(this::toResponse);
        return PageResponse.from(page);
    }

    public List<EmployeeResponse> listActiveMechanics() {
        List<Employee> mechanics = employeeRepository.findByActiveTrueAndDesignationIgnoreCaseContaining("mechanic");
        if (mechanics.isEmpty()) {
            mechanics = employeeRepository.findByActiveTrue();
        }
        return mechanics.stream().map(this::toResponse).toList();
    }

    public EmployeeResponse getById(Long id) {
        return toResponse(findEntity(id));
    }

    @Transactional
    public EmployeeResponse create(EmployeeRequest req) {
        String email = req.getEmail().trim().toLowerCase();
        if (employeeRepository.existsByEmail(email)) {
            throw new DuplicateResourceException("Employee email already exists: " + email);
        }
        Employee e = new Employee();
        String code;
        do {
            code = codeGenerator.generate("EMP");
        } while (employeeRepository.existsByEmployeeCode(code));
        e.setEmployeeCode(code);
        applyRequest(e, req);
        return toResponse(employeeRepository.save(e));
    }

    @Transactional
    public EmployeeResponse update(Long id, EmployeeRequest req) {
        Employee e = findEntity(id);
        String email = req.getEmail().trim().toLowerCase();
        if (!e.getEmail().equalsIgnoreCase(email) && employeeRepository.existsByEmail(email)) {
            throw new DuplicateResourceException("Employee email already exists: " + email);
        }
        applyRequest(e, req);
        return toResponse(employeeRepository.save(e));
    }

    @Transactional
    public void delete(Long id) {
        Employee e = findEntity(id);
        e.setActive(false);
        employeeRepository.save(e);
    }

    private void applyRequest(Employee e, EmployeeRequest req) {
        e.setFullName(req.getFullName().trim());
        e.setEmail(req.getEmail().trim().toLowerCase());
        e.setPhone(req.getPhone().trim());
        e.setDesignation(req.getDesignation().trim());
        e.setSpecialization(req.getSpecialization());
        e.setHireDate(req.getHireDate());
        e.setSalary(req.getSalary());
        if (req.getActive() != null) {
            e.setActive(req.getActive());
        }
        if (req.getUserId() != null) {
            User user = userRepository.findById(req.getUserId())
                    .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + req.getUserId()));
            e.setUser(user);
        }
    }

    public Employee findEntity(Long id) {
        return employeeRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Employee not found with id: " + id));
    }

    public EmployeeResponse toResponse(Employee e) {
        EmployeeResponse r = new EmployeeResponse();
        r.setId(e.getId());
        r.setEmployeeCode(e.getEmployeeCode());
        if (e.getUser() != null) {
            r.setUserId(e.getUser().getId());
            r.setUsername(e.getUser().getUsername());
        }
        r.setFullName(e.getFullName());
        r.setEmail(e.getEmail());
        r.setPhone(e.getPhone());
        r.setDesignation(e.getDesignation());
        r.setSpecialization(e.getSpecialization());
        r.setHireDate(e.getHireDate());
        r.setSalary(e.getSalary());
        r.setActive(e.getActive());
        r.setCreatedAt(e.getCreatedAt());
        return r;
    }
}
