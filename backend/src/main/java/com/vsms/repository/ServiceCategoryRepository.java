package com.vsms.repository;

import com.vsms.entity.ServiceCategory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.List;

public interface ServiceCategoryRepository extends JpaRepository<ServiceCategory, Long> {
    boolean existsByCode(String code);
    boolean existsByName(String name);
    List<ServiceCategory> findByActiveTrueOrderByNameAsc();

    @Query("SELECT sc FROM ServiceCategory sc WHERE " +
           "(:active IS NULL OR sc.active = :active) AND " +
           "(:search IS NULL OR LOWER(sc.name) LIKE LOWER(CONCAT('%', :search, '%')) OR " +
           "LOWER(sc.code) LIKE LOWER(CONCAT('%', :search, '%')))")
    Page<ServiceCategory> searchCategories(@Param("search") String search,
                                           @Param("active") Boolean active,
                                           Pageable pageable);
}
