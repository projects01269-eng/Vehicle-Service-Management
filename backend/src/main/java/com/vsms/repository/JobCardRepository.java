package com.vsms.repository;

import com.vsms.entity.JobCard;
import com.vsms.entity.enums.ServiceStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.Optional;

public interface JobCardRepository extends JpaRepository<JobCard, Long> {
    Optional<JobCard> findByBookingId(Long bookingId);
    boolean existsByBookingId(Long bookingId);
    long countByStatus(ServiceStatus status);

    @Query("SELECT j FROM JobCard j JOIN j.booking b JOIN b.vehicle v JOIN b.customer c " +
           "LEFT JOIN j.mechanic m WHERE " +
           "(:status IS NULL OR j.status = :status) AND " +
           "(:mechanicId IS NULL OR m.id = :mechanicId) AND " +
           "(:search IS NULL OR LOWER(j.jobCardNumber) LIKE LOWER(CONCAT('%', :search, '%')) OR " +
           "LOWER(b.bookingCode) LIKE LOWER(CONCAT('%', :search, '%')) OR " +
           "LOWER(v.registrationNumber) LIKE LOWER(CONCAT('%', :search, '%')) OR " +
           "LOWER(c.fullName) LIKE LOWER(CONCAT('%', :search, '%')))")
    Page<JobCard> searchJobCards(@Param("search") String search,
                                 @Param("status") ServiceStatus status,
                                 @Param("mechanicId") Long mechanicId,
                                 Pageable pageable);
}
