package com.sullam.erp.dto;

import com.sullam.erp.entity.Invoice;
import com.sullam.erp.entity.PaymentMethod;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public record InvoiceResponse(
        Long id,
        String invoiceNumber,
        LocalDateTime createdAt,
        BigDecimal totalAmount,
        PaymentMethod paymentMethod,
        PartyResponse party,
        List<InvoiceItemResponse> items
) {

    public static InvoiceResponse from(Invoice invoice) {
        return new InvoiceResponse(
                invoice.getId(),
                invoice.getInvoiceNumber(),
                invoice.getCreatedAt(),
                invoice.getTotalAmount(),
                invoice.getPaymentMethod(),
                invoice.getParty() == null ? null : PartyResponse.from(invoice.getParty()),
                invoice.getItems().stream().map(InvoiceItemResponse::from).toList()
        );
    }
}
