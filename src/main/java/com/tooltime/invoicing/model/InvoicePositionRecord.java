package com.tooltime.invoicing.model;

public record InvoicePositionRecord(
        String description,
        long amountCents
) {
}
