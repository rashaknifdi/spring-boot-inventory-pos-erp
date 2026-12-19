package com.sullam.erp.service;

import com.sullam.erp.dto.DashboardSummaryResponse;
import com.sullam.erp.dto.InvoiceResponse;
import com.sullam.erp.dto.ProductResponse;
import com.sullam.erp.repository.InvoiceRepository;
import com.sullam.erp.repository.ProductRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.util.List;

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
        List<ProductResponse> lowStockProducts = productRepository.findLowStockProducts()
                .stream()
                .map(ProductResponse::from)
                .toList();
        List<InvoiceResponse> recentInvoices = invoiceRepository
                .findTop10ByOrderByCreatedAtDesc()
                .stream()
                .map(InvoiceResponse::from)
                .toList();

        return new DashboardSummaryResponse(
                safe(invoiceRepository.sumTotalRevenue()),
                safe(invoiceRepository.sumTotalProfit()),
                lowStockProducts.size(),
                lowStockProducts,
                recentInvoices
        );
    }

    @Transactional(readOnly = true)
    public List<ProductResponse> getLowStockAlerts() {
        return productRepository.findLowStockProducts()
                .stream()
                .map(ProductResponse::from)
                .toList();
    }

    @Transactional(readOnly = true)
    public byte[] exportCsvReport() {
        DashboardSummaryResponse summary = getSummary();
        StringBuilder csv = new StringBuilder("\uFEFF");
        csv.append("النوع,الاسم,القيمة,التاريخ\r\n");
        csv.append(csvRow("إجمالي الإيرادات", "إجمالي الإيرادات",
                summary.totalRevenue().toPlainString(), ""));
        csv.append(csvRow("إجمالي الربح", "إجمالي الربح",
                summary.totalProfit().toPlainString(), ""));
        csv.append(csvRow("تنبيهات المخزون", "عدد المنتجات",
                String.valueOf(summary.lowStockCount()), ""));

        summary.lowStockProducts().forEach(product ->
                csv.append(csvRow(
                        "منتج منخفض المخزون",
                        product.name(),
                        "متوفر: " + product.stockQuantity(),
                        ""
                ))
        );
        summary.recentInvoices().forEach(invoice ->
                csv.append(csvRow(
                        "فاتورة حديثة",
                        invoice.invoiceNumber(),
                        invoice.totalAmount().toPlainString(),
                        invoice.createdAt().toString()
                ))
        );
        return csv.toString().getBytes(StandardCharsets.UTF_8);
    }

    private String csvRow(String type, String name, String value, String date) {
        return String.join(",", List.of(
                csvEscape(type),
                csvEscape(name),
                csvEscape(value),
                csvEscape(date)
        )) + "\r\n";
    }

    private String csvEscape(String value) {
        return "\"" + value.replace("\"", "\"\"") + "\"";
    }

    private BigDecimal safe(BigDecimal value) {
        return value == null ? BigDecimal.ZERO : value;
    }
}
