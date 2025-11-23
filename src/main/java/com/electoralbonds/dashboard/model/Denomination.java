package com.electoralbonds.dashboard.model;

import lombok.Getter;

@Getter
public enum Denomination {

    ONE_THOUSAND("1,000", 1000L),
    TEN_THOUSAND("10,000", 10_000L),
    ONE_LAKH("1,00,000", 100000L),
    TEN_LAKH("10,00,000", 10_00_000L),
    ONE_CRORE("1,00,00,000", 100_00_000L);

    private final String amount;
    private final Long value;

    Denomination(String amount, Long value) {
        this.amount = amount;
        this.value = value;
    }


    public static Denomination of(String value) {
        for (Denomination denomination: values()) {
            if (denomination.getAmount().equals(value)) return denomination;
        }
        return null;
    }
}
