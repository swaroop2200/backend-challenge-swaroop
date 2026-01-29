package com.tooltime.invoicing.service;

import com.tooltime.invoicing.api.dto.CreateInvoiceRequest;
import com.tooltime.invoicing.model.InvoiceRecord;

import java.time.YearMonth;
import java.util.Optional;
import java.util.UUID;

public interface InvoiceService {
    InvoiceRecord create(CreateInvoiceRequest request);

    Optional<InvoiceRecord> findById(UUID invoiceId);

    long totalForCustomerInMonth(UUID customerId, YearMonth monthUtc);
}
