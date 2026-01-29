package com.tooltime.invoicing.api.dto;

import java.math.BigDecimal;

public record InvoicePositionResponse(
        String description,
        BigDecimal amount
) {
}
