package com.tooltime.invoicing.api.dto;

import java.math.BigDecimal;
import java.util.UUID;

public record MonthlyTotalResponse(
        UUID customerId,
        String month,
        BigDecimal totalAmount
) {
}
