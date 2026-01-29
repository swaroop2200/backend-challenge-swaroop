package com.tooltime.invoicing.api.dto;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;

public record InvoiceResponse(
        UUID id,
        String code,
        String title,
        String description,
        OffsetDateTime issuedAt,
        UUID customerId,
        List<InvoicePositionResponse> positions,
        BigDecimal totalAmount
) {
}
