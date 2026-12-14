package com.sullam.erp.dto;

import com.sullam.erp.entity.PartyType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

public record PartyRequest(
        @NotBlank @Size(max = 120) String name,
        @NotNull PartyType type,
        @NotBlank @Size(max = 30) String phone,
        @PositiveOrZero BigDecimal balance
) {
}
