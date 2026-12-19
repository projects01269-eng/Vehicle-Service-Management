package com.vsms.repository;

import com.vsms.entity.Invoice;
import com.vsms.entity.enums.PaymentStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.Optional;

public interface InvoiceRepository extends JpaRepository<Invoice, Long> {
    Optional<Invoice> findByJobCardId(Long jobCardId);
    boolean existsByJobCardId(Long jobCardId);
    long countByPaymentStatus(PaymentStatus status);

    @Query("SELECT COALESCE(SUM(i.totalAmount), 0) FROM Invoice i WHERE i.issuedAt >= :start AND i.issuedAt < :end")
    BigDecimal sumTotalAmountBetween(@Param("start") Instant start, @Param("end") Instant end);

    @Query("SELECT COALESCE(SUM(i.totalAmount - i.paidAmount), 0) FROM Invoice i WHERE i.paymentStatus <> 'PAID'")
    BigDecimal sumOutstandingAmount();

    @Query("SELECT i FROM Invoice i JOIN i.customer c JOIN i.vehicle v WHERE " +
           "(:status IS NULL OR i.paymentStatus = :status) AND " +
           "(:search IS NULL OR LOWER(i.invoiceNumber) LIKE LOWER(CONCAT('%', :search, '%')) OR " +
           "LOWER(c.fullName) LIKE LOWER(CONCAT('%', :search, '%')) OR " +
           "LOWER(v.registrationNumber) LIKE LOWER(CONCAT('%', :search, '%')))")
    Page<Invoice> searchInvoices(@Param("search") String search,
                                 @Param("status") PaymentStatus status,
                                 Pageable pageable);
}
