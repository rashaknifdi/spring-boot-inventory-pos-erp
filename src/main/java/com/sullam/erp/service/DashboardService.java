package com.sullam.erp.service;

import com.sullam.erp.dto.DashboardSummaryResponse;
import com.sullam.erp.repository.InvoiceRepository;
import com.sullam.erp.repository.ProductRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Service
public class DashboardService {

    private final ProductRepository productRepository;
    private final InvoiceRepository invoiceRepository;

    public DashboardService(ProductRepository productRepository, InvoiceRepository invoiceRepository) {
        this.productRepository = productRepository;
        this.invoiceRepository = invoiceRepository;
    }

    @Transactional(readOnly = true)
    public DashboardSummaryResponse getSummary() {
        LocalDate today = LocalDate.now();
        LocalDateTime start = today.atStartOfDay();
        LocalDateTime end = today.plusDays(1).atStartOfDay();

        return new DashboardSummaryResponse(
                safe(invoiceRepository.sumSalesBetween(start, end)),
                safe(invoiceRepository.calculateProfitBetween(start, end)),
                safe(productRepository.calculateInventoryValue()),
                productRepository.countLowStockProducts(),
                invoiceRepository.countByCreatedAtBetween(start, end)
        );
    }

    private BigDecimal safe(BigDecimal value) {
        return value == null ? BigDecimal.ZERO : value;
    }
}
