package com.sullam.erp.dto;

import java.math.BigDecimal;
import java.util.List;

public record DashboardSummaryResponse(
        BigDecimal totalRevenue,
        BigDecimal totalProfit,
        long lowStockCount,
        List<ProductResponse> lowStockProducts,
        List<InvoiceResponse> recentInvoices
) {
}
