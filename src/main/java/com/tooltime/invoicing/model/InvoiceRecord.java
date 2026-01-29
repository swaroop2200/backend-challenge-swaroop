package com.tooltime.invoicing.model;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;

public record InvoiceRecord(
        UUID id,
        String code,
        String title,
        String description,
        OffsetDateTime issuedAtUtc,
        UUID customerId,
        long totalAmountCents,
        List<InvoicePositionRecord> positions
) {
    public long totalCents() {
        return totalAmountCents;
    }
}
