package com.vsms.service;

import com.vsms.dto.PageResponse;
import com.vsms.dto.VehicleDTOs.*;
import com.vsms.entity.Customer;
import com.vsms.entity.Vehicle;
import com.vsms.exception.DuplicateResourceException;
import com.vsms.exception.ResourceNotFoundException;
import com.vsms.repository.VehicleRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class VehicleService {

    private final VehicleRepository vehicleRepository;
    private final CustomerService customerService;
    private final CodeGenerator codeGenerator;

    public VehicleService(VehicleRepository vehicleRepository,
                          CustomerService customerService,
                          CodeGenerator codeGenerator) {
        this.vehicleRepository = vehicleRepository;
        this.customerService = customerService;
        this.codeGenerator = codeGenerator;
    }

    public PageResponse<VehicleResponse> list(String search, Long customerId, Pageable pageable) {
        String normalized = (search == null || search.isBlank()) ? null : search.trim();
        Page<VehicleResponse> page = vehicleRepository.searchVehicles(normalized, customerId, pageable)
                .map(this::toResponse);
        return PageResponse.from(page);
    }

    public List<VehicleResponse> listByCustomer(Long customerId) {
        return vehicleRepository.findByCustomerId(customerId).stream().map(this::toResponse).toList();
    }

    public VehicleResponse getById(Long id) {
        return toResponse(findEntity(id));
    }

    @Transactional
    public VehicleResponse create(VehicleRequest req) {
        String regNo = req.getRegistrationNumber().trim().toUpperCase();
        if (vehicleRepository.existsByRegistrationNumber(regNo)) {
            throw new DuplicateResourceException("Registration number already exists: " + regNo);
        }
        String vin = normalize(req.getVinChassisNumber());
        if (vin != null && vehicleRepository.existsByVinChassisNumber(vin)) {
            throw new DuplicateResourceException("VIN/Chassis number already exists: " + vin);
        }
        Customer customer = customerService.findEntity(req.getCustomerId());
        Vehicle v = new Vehicle();
        String code;
        do {
            code = codeGenerator.generate("VEH");
        } while (vehicleRepository.existsByVehicleCode(code));
        v.setVehicleCode(code);
        v.setCustomer(customer);
        v.setRegistrationNumber(regNo);
        v.setMake(req.getMake().trim());
        v.setModel(req.getModel().trim());
        v.setManufactureYear(req.getManufactureYear());
        v.setVehicleType(req.getVehicleType().trim());
        v.setFuelType(req.getFuelType().trim());
        v.setVinChassisNumber(vin);
        v.setColor(req.getColor());
        v.setCurrentMileage(req.getCurrentMileage() != null ? req.getCurrentMileage() : 0);
        return toResponse(vehicleRepository.save(v));
    }

    @Transactional
    public VehicleResponse update(Long id, VehicleRequest req) {
        Vehicle v = findEntity(id);
        String regNo = req.getRegistrationNumber().trim().toUpperCase();
        if (!v.getRegistrationNumber().equalsIgnoreCase(regNo) && vehicleRepository.existsByRegistrationNumber(regNo)) {
            throw new DuplicateResourceException("Registration number already exists: " + regNo);
        }
        String vin = normalize(req.getVinChassisNumber());
        if (vin != null && !vin.equalsIgnoreCase(v.getVinChassisNumber()) && vehicleRepository.existsByVinChassisNumber(vin)) {
            throw new DuplicateResourceException("VIN/Chassis number already exists: " + vin);
        }
        Customer customer = customerService.findEntity(req.getCustomerId());
        v.setCustomer(customer);
        v.setRegistrationNumber(regNo);
        v.setMake(req.getMake().trim());
        v.setModel(req.getModel().trim());
        v.setManufactureYear(req.getManufactureYear());
        v.setVehicleType(req.getVehicleType().trim());
        v.setFuelType(req.getFuelType().trim());
        v.setVinChassisNumber(vin);
        v.setColor(req.getColor());
        if (req.getCurrentMileage() != null) {
            v.setCurrentMileage(req.getCurrentMileage());
        }
        return toResponse(vehicleRepository.save(v));
    }

    @Transactional
    public void delete(Long id) {
        vehicleRepository.delete(findEntity(id));
    }

    public Vehicle findEntity(Long id) {
        return vehicleRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Vehicle not found with id: " + id));
    }

    private String normalize(String s) {
        return (s == null || s.isBlank()) ? null : s.trim().toUpperCase();
    }

    public VehicleResponse toResponse(Vehicle v) {
        VehicleResponse r = new VehicleResponse();
        r.setId(v.getId());
        r.setVehicleCode(v.getVehicleCode());
        r.setCustomerId(v.getCustomer().getId());
        r.setCustomerCode(v.getCustomer().getCustomerCode());
        r.setCustomerName(v.getCustomer().getFullName());
        r.setCustomerPhone(v.getCustomer().getPhone());
        r.setRegistrationNumber(v.getRegistrationNumber());
        r.setMake(v.getMake());
        r.setModel(v.getModel());
        r.setManufactureYear(v.getManufactureYear());
        r.setVehicleType(v.getVehicleType());
        r.setFuelType(v.getFuelType());
        r.setVinChassisNumber(v.getVinChassisNumber());
        r.setColor(v.getColor());
        r.setCurrentMileage(v.getCurrentMileage());
        r.setCreatedAt(v.getCreatedAt());
        return r;
    }
}
