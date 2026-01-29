package com.tooltime.invoicing.service;

import com.tooltime.invoicing.api.dto.CreateInvoiceRequest;
import com.tooltime.invoicing.api.dto.InvoicePositionRequest;
import com.tooltime.invoicing.model.InvoicePositionRecord;
import com.tooltime.invoicing.model.InvoiceRecord;
import com.tooltime.invoicing.repository.InvoiceRepository;
import org.springframework.stereotype.Service;

import java.time.OffsetDateTime;
import java.time.YearMonth;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
public class JdbcInvoiceService implements InvoiceService {
    private final InvoiceRepository invoiceRepository;

    public JdbcInvoiceService(InvoiceRepository invoiceRepository) {
        this.invoiceRepository = invoiceRepository;
    }

    @Override
    public InvoiceRecord create(CreateInvoiceRequest request) {
        List<InvoicePositionRecord> positions = request.positions().stream()
                .map(this::toPositionRecord)
                .toList();

        long positionsTotalCents = positions.stream().mapToLong(InvoicePositionRecord::amountCents).sum();
        long requestedTotalCents = AmountUtil.toCents(request.totalAmount());
        if (positionsTotalCents != requestedTotalCents) {
            throw new TotalAmountMismatchException();
        }

        OffsetDateTime issuedAtUtc = request.issuedAt().withOffsetSameInstant(ZoneOffset.UTC);
        InvoiceRecord record = new InvoiceRecord(
                UUID.randomUUID(),
                request.code(),
                request.title(),
                request.description(),
                issuedAtUtc,
                request.customerId(),
                requestedTotalCents,
                positions
        );

        invoiceRepository.insertInvoice(record);
        return record;
    }

    @Override
    public Optional<InvoiceRecord> findById(UUID invoiceId) {
        return invoiceRepository.findById(invoiceId);
    }

    @Override
    public long totalForCustomerInMonth(UUID customerId, YearMonth monthUtc) {
        OffsetDateTime start = monthUtc.atDay(1).atStartOfDay().atOffset(ZoneOffset.UTC);
        OffsetDateTime end = monthUtc.plusMonths(1).atDay(1).atStartOfDay().atOffset(ZoneOffset.UTC);
        return invoiceRepository.totalForCustomerBetween(customerId, start, end);
    }

    private InvoicePositionRecord toPositionRecord(InvoicePositionRequest position) {
        long cents = AmountUtil.toCents(position.amount());
        return new InvoicePositionRecord(position.description(), cents);
    }
}
