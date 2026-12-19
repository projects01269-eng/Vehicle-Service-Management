package com.vsms.repository;

import com.vsms.entity.InventoryTransaction;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface InventoryTransactionRepository extends JpaRepository<InventoryTransaction, Long> {
    @Query("SELECT t FROM InventoryTransaction t WHERE " +
           "(:sparePartId IS NULL OR t.sparePart.id = :sparePartId) " +
           "ORDER BY t.createdAt DESC")
    Page<InventoryTransaction> findByFilter(@Param("sparePartId") Long sparePartId, Pageable pageable);
}
