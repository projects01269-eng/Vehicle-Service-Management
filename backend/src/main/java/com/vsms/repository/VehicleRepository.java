package com.vsms.repository;

import com.vsms.entity.Vehicle;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.List;

public interface VehicleRepository extends JpaRepository<Vehicle, Long> {
    boolean existsByRegistrationNumber(String registrationNumber);
    boolean existsByVinChassisNumber(String vinChassisNumber);
    boolean existsByVehicleCode(String vehicleCode);
    List<Vehicle> findByCustomerId(Long customerId);
    long countByCustomerId(Long customerId);

    @Query("SELECT v FROM Vehicle v JOIN v.customer c WHERE " +
           "(:customerId IS NULL OR c.id = :customerId) AND " +
           "(:search IS NULL OR LOWER(v.registrationNumber) LIKE LOWER(CONCAT('%', :search, '%')) OR " +
           "LOWER(v.vehicleCode) LIKE LOWER(CONCAT('%', :search, '%')) OR " +
           "LOWER(v.make) LIKE LOWER(CONCAT('%', :search, '%')) OR " +
           "LOWER(v.model) LIKE LOWER(CONCAT('%', :search, '%')) OR " +
           "LOWER(c.fullName) LIKE LOWER(CONCAT('%', :search, '%')))")
    Page<Vehicle> searchVehicles(@Param("search") String search,
                                 @Param("customerId") Long customerId,
                                 Pageable pageable);
}
