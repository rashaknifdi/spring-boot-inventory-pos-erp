package com.sullam.erp.repository;

import com.sullam.erp.entity.Invoice;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface InvoiceRepository extends JpaRepository<Invoice, Long> {

    Optional<Invoice> findByInvoiceNumber(String invoiceNumber);

    List<Invoice> findTop10ByOrderByCreatedAtDesc();

    @Query("select coalesce(sum(i.totalAmount), 0) from Invoice i")
    BigDecimal sumTotalRevenue();

    @Query("""
            select coalesce(sum(ii.subtotal - (ii.quantity * ii.product.costPrice)), 0)
            from InvoiceItem ii
            """)
    BigDecimal sumTotalProfit();

    @Query("""
            select coalesce(sum(i.totalAmount), 0)
            from Invoice i
            where i.createdAt >= :start and i.createdAt < :end
            """)
    BigDecimal sumSalesBetween(@Param("start") LocalDateTime start,
                               @Param("end") LocalDateTime end);

    @Query("""
            select coalesce(sum(ii.subtotal - (ii.quantity * ii.product.costPrice)), 0)
            from InvoiceItem ii
            where ii.invoice.createdAt >= :start and ii.invoice.createdAt < :end
            """)
    BigDecimal calculateProfitBetween(@Param("start") LocalDateTime start,
                                      @Param("end") LocalDateTime end);

    long countByCreatedAtBetween(LocalDateTime start, LocalDateTime end);
}
