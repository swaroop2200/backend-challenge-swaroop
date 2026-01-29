package com.tooltime.invoicing.service;

import java.math.BigDecimal;
import java.math.RoundingMode;

public final class AmountUtil {
    private AmountUtil() {
    }

    public static long toCents(BigDecimal amount) {
        BigDecimal normalized = amount.setScale(2, RoundingMode.UNNECESSARY);
        return normalized.movePointRight(2).longValueExact();
    }

    public static BigDecimal toAmount(long cents) {
        return BigDecimal.valueOf(cents, 2);
    }
}
