package com.vsms.repository;

import com.vsms.entity.ServiceBooking;
import com.vsms.entity.enums.ServiceStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.time.LocalDate;
import java.util.List;

public interface ServiceBookingRepository extends JpaRepository<ServiceBooking, Long> {
    long countByStatus(ServiceStatus status);
    long countByBookingDate(LocalDate bookingDate);
    long countByBookingDateBetween(LocalDate start, LocalDate end);
    long countByBookingDateBetweenAndStatus(LocalDate start, LocalDate end, ServiceStatus status);
    List<ServiceBooking> findByVehicleIdOrderByBookingDateDescCreatedAtDesc(Long vehicleId);

    @Query("SELECT b FROM ServiceBooking b JOIN b.customer c JOIN b.vehicle v " +
           "LEFT JOIN b.assignedMechanic m WHERE " +
           "(:status IS NULL OR b.status = :status) AND " +
           "(:mechanicId IS NULL OR m.id = :mechanicId) AND " +
           "(:date IS NULL OR b.bookingDate = :date) AND " +
           "(:search IS NULL OR LOWER(b.bookingCode) LIKE LOWER(CONCAT('%', :search, '%')) OR " +
           "LOWER(c.fullName) LIKE LOWER(CONCAT('%', :search, '%')) OR " +
           "LOWER(v.registrationNumber) LIKE LOWER(CONCAT('%', :search, '%')))")
    Page<ServiceBooking> searchBookings(@Param("search") String search,
                                        @Param("status") ServiceStatus status,
                                        @Param("mechanicId") Long mechanicId,
                                        @Param("date") LocalDate date,
                                        Pageable pageable);
}
