package com.sullam.erp.dto;

import com.sullam.erp.entity.Party;
import com.sullam.erp.entity.PartyType;

import java.math.BigDecimal;

public record PartyResponse(
        Long id,
        String name,
        PartyType type,
        String phone,
        BigDecimal balance
) {

    public static PartyResponse from(Party party) {
        return new PartyResponse(
                party.getId(),
                party.getName(),
                party.getType(),
                party.getPhone(),
                party.getBalance()
        );
    }
}
