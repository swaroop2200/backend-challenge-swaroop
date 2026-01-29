package com.tooltime.invoicing.repository;

import com.tooltime.invoicing.model.InvoiceRecord;

import java.time.OffsetDateTime;
import java.util.Optional;
import java.util.UUID;

public interface InvoiceRepository {
    void insertInvoice(InvoiceRecord record);

    Optional<InvoiceRecord> findById(UUID invoiceId);

    long totalForCustomerBetween(UUID customerId, OffsetDateTime startInclusive, OffsetDateTime endExclusive);
}
