package com.sullam.erp.dto;

import java.math.BigDecimal;

public record DashboardSummaryResponse(
        BigDecimal dailySales,
        BigDecimal netProfit,
        BigDecimal inventoryValue,
        long lowStockAlerts,
        long dailyInvoiceCount
) {
}
