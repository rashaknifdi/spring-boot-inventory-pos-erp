package com.sullam.erp.dto;

import com.sullam.erp.entity.PaymentMethod;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

import java.util.List;

public record InvoiceRequest(
        Long partyId,
        @NotNull PaymentMethod paymentMethod,
        @NotEmpty List<@Valid InvoiceItemRequest> items
) {
}
