package com.vsms.repository;

import com.vsms.entity.SparePart;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.List;

public interface SparePartRepository extends JpaRepository<SparePart, Long> {
    boolean existsByPartCode(String partCode);

    @Query("SELECT p FROM SparePart p WHERE p.active = true AND p.stockQuantity <= p.reorderLevel ORDER BY p.stockQuantity ASC")
    List<SparePart> findLowStockParts();

    @Query("SELECT COUNT(p) FROM SparePart p WHERE p.active = true AND p.stockQuantity <= p.reorderLevel")
    long countLowStockParts();

    @Query("SELECT p FROM SparePart p WHERE " +
           "(:lowStockOnly = false OR p.stockQuantity <= p.reorderLevel) AND " +
           "(:active IS NULL OR p.active = :active) AND " +
           "(:search IS NULL OR LOWER(p.name) LIKE LOWER(CONCAT('%', :search, '%')) OR " +
           "LOWER(p.partCode) LIKE LOWER(CONCAT('%', :search, '%')) OR " +
           "LOWER(p.brand) LIKE LOWER(CONCAT('%', :search, '%')) OR " +
           "LOWER(p.category) LIKE LOWER(CONCAT('%', :search, '%')))")
    Page<SparePart> searchParts(@Param("search") String search,
                                @Param("lowStockOnly") boolean lowStockOnly,
                                @Param("active") Boolean active,
                                Pageable pageable);
}
