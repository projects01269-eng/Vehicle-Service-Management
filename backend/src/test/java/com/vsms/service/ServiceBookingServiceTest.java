package com.vsms.service;

import com.vsms.dto.BookingDTOs.BookingRequest;
import com.vsms.dto.BookingDTOs.BookingResponse;
import com.vsms.entity.*;
import com.vsms.entity.enums.ServiceStatus;
import com.vsms.exception.BadRequestException;
import com.vsms.repository.JobCardRepository;
import com.vsms.repository.ServiceBookingRepository;
import com.vsms.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ServiceBookingServiceTest {

    @Mock private ServiceBookingRepository bookingRepository;
    @Mock private CustomerService customerService;
    @Mock private VehicleService vehicleService;
    @Mock private ServiceCategoryService categoryService;
    @Mock private EmployeeService employeeService;
    @Mock private JobCardRepository jobCardRepository;
    @Mock private UserRepository userRepository;
    @Mock private CodeGenerator codeGenerator;

    @InjectMocks
    private ServiceBookingService bookingService;

    @Test
    void createBooking_WithMechanic_SetsStatusAssigned() {
        Customer c = new Customer(); c.setId(1L); c.setFullName("Ananya"); c.setPhone("9123456780");
        Vehicle v = new Vehicle(); v.setId(2L); v.setCustomer(c); v.setRegistrationNumber("MH12XY9999"); v.setMake("Hyundai"); v.setModel("i20");
        ServiceCategory sc = new ServiceCategory(); sc.setId(3L); sc.setName("General Service");
        Employee mech = new Employee(); mech.setId(4L); mech.setFullName("Vikram");

        when(customerService.findEntity(1L)).thenReturn(c);
        when(vehicleService.findEntity(2L)).thenReturn(v);
        when(categoryService.findEntity(3L)).thenReturn(sc);
        when(employeeService.findEntity(4L)).thenReturn(mech);
        when(codeGenerator.generate("BK")).thenReturn("BK-261219-0001");
        when(bookingRepository.save(any(ServiceBooking.class))).thenAnswer(inv -> {
            ServiceBooking b = inv.getArgument(0); b.setId(10L); return b;
        });
        when(jobCardRepository.findByBookingId(10L)).thenReturn(Optional.empty());

        BookingRequest req = new BookingRequest();
        req.setCustomerId(1L);
        req.setVehicleId(2L);
        req.setServiceCategoryId(3L);
        req.setAssignedMechanicId(4L);
        req.setBookingDate(LocalDate.now());

        BookingResponse resp = bookingService.create(req);
        assertEquals(ServiceStatus.ASSIGNED.name(), resp.getStatus());
        assertEquals("Vikram", resp.getAssignedMechanicName());
    }

    @Test
    void createBooking_MismatchedVehicleOwner_ThrowsBadRequest() {
        Customer owner = new Customer(); owner.setId(1L);
        Customer other = new Customer(); other.setId(99L);
        Vehicle v = new Vehicle(); v.setId(2L); v.setCustomer(owner);

        when(customerService.findEntity(99L)).thenReturn(other);
        when(vehicleService.findEntity(2L)).thenReturn(v);

        BookingRequest req = new BookingRequest();
        req.setCustomerId(99L);
        req.setVehicleId(2L);
        req.setServiceCategoryId(3L);
        req.setBookingDate(LocalDate.now());

        assertThrows(BadRequestException.class, () -> bookingService.create(req));
    }
}
