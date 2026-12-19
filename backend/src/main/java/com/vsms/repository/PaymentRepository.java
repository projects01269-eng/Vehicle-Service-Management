package com.vsms.repository;

import com.vsms.entity.Payment;
import com.vsms.entity.enums.PaymentMethod;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

public interface PaymentRepository extends JpaRepository<Payment, Long> {
    List<Payment> findByInvoiceIdOrderByPaymentDateDesc(Long invoiceId);

    @Query("SELECT COALESCE(SUM(p.amount), 0) FROM Payment p WHERE p.paymentDate >= :start AND p.paymentDate < :end")
    BigDecimal sumPaymentsBetween(@Param("start") Instant start, @Param("end") Instant end);

    @Query("SELECT p FROM Payment p JOIN p.invoice i JOIN i.customer c WHERE " +
           "(:invoiceId IS NULL OR i.id = :invoiceId) AND " +
           "(:method IS NULL OR p.paymentMethod = :method) AND " +
           "(:search IS NULL OR LOWER(p.paymentReference) LIKE LOWER(CONCAT('%', :search, '%')) OR " +
           "LOWER(i.invoiceNumber) LIKE LOWER(CONCAT('%', :search, '%')) OR " +
           "LOWER(c.fullName) LIKE LOWER(CONCAT('%', :search, '%')))")
    Page<Payment> searchPayments(@Param("search") String search,
                                 @Param("invoiceId") Long invoiceId,
                                 @Param("method") PaymentMethod method,
                                 Pageable pageable);
}
