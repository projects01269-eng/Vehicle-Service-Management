package com.vsms.service;

import com.vsms.dto.CustomerDTOs.CustomerRequest;
import com.vsms.dto.CustomerDTOs.CustomerResponse;
import com.vsms.entity.Customer;
import com.vsms.exception.DuplicateResourceException;
import com.vsms.exception.ResourceNotFoundException;
import com.vsms.repository.CustomerRepository;
import com.vsms.repository.VehicleRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CustomerServiceTest {

    @Mock
    private CustomerRepository customerRepository;
    @Mock
    private VehicleRepository vehicleRepository;
    @Mock
    private CodeGenerator codeGenerator;

    @InjectMocks
    private CustomerService customerService;

    private CustomerRequest request;

    @BeforeEach
    void setUp() {
        request = new CustomerRequest();
        request.setFullName("Aarav Sharma");
        request.setPhone("9876543210");
        request.setEmail("aarav@example.com");
        request.setCity("Bengaluru");
    }

    @Test
    void createCustomer_Success() {
        when(customerRepository.existsByPhone("9876543210")).thenReturn(false);
        when(customerRepository.existsByEmail("aarav@example.com")).thenReturn(false);
        when(codeGenerator.generate("CUST")).thenReturn("CUST-261219-ABCD");
        when(customerRepository.existsByCustomerCode("CUST-261219-ABCD")).thenReturn(false);
        when(customerRepository.save(any(Customer.class))).thenAnswer(inv -> {
            Customer c = inv.getArgument(0);
            c.setId(1L);
            return c;
        });
        when(vehicleRepository.countByCustomerId(1L)).thenReturn(0L);

        CustomerResponse resp = customerService.create(request);

        assertEquals(1L, resp.getId());
        assertEquals("CUST-261219-ABCD", resp.getCustomerCode());
        assertEquals("Aarav Sharma", resp.getFullName());
        verify(customerRepository, times(1)).save(any(Customer.class));
    }

    @Test
    void createCustomer_DuplicatePhone_ThrowsConflict() {
        when(customerRepository.existsByPhone("9876543210")).thenReturn(true);
        assertThrows(DuplicateResourceException.class, () -> customerService.create(request));
        verify(customerRepository, never()).save(any());
    }

    @Test
    void getById_NotFound_ThrowsException() {
        when(customerRepository.findById(99L)).thenReturn(Optional.empty());
        assertThrows(ResourceNotFoundException.class, () -> customerService.getById(99L));
    }
}
