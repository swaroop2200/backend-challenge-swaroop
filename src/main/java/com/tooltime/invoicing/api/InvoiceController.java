package com.tooltime.invoicing.api;

import com.tooltime.invoicing.api.dto.CreateInvoiceRequest;
import com.tooltime.invoicing.api.dto.InvoicePositionResponse;
import com.tooltime.invoicing.api.dto.InvoiceResponse;
import com.tooltime.invoicing.api.dto.MonthlyTotalResponse;
import com.tooltime.invoicing.model.InvoiceRecord;
import com.tooltime.invoicing.model.InvoicePositionRecord;
import com.tooltime.invoicing.service.AmountUtil;
import com.tooltime.invoicing.service.InvoiceService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import java.time.YearMonth;
import java.time.ZoneOffset;
import java.util.List;
import java.util.UUID;

@RestController
public class InvoiceController {

    private final InvoiceService invoiceService;

    public InvoiceController(InvoiceService invoiceService) {
        this.invoiceService = invoiceService;
    }

    @PostMapping("/invoices")
    public ResponseEntity<InvoiceResponse> createInvoice(@Valid @RequestBody CreateInvoiceRequest request) {
        InvoiceRecord record = invoiceService.create(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(toResponse(record));
    }

    @GetMapping("/invoices/{invoiceId}")
    public InvoiceResponse getInvoice(@PathVariable UUID invoiceId) {
        return invoiceService.findById(invoiceId)
                .map(this::toResponse)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Invoice not found"));
    }

    @GetMapping("/customers/{customerId}/invoices/total")
    public MonthlyTotalResponse getCurrentMonthTotal(@PathVariable UUID customerId) {
        // We might need to consider customer locale to get current month.
        YearMonth currentMonthUtc = YearMonth.now(ZoneOffset.UTC);
        long totalCents = invoiceService.totalForCustomerInMonth(customerId, currentMonthUtc);
        return new MonthlyTotalResponse(customerId, currentMonthUtc.toString(), AmountUtil.toAmount(totalCents));
    }

    private InvoiceResponse toResponse(InvoiceRecord record) {
        List<InvoicePositionResponse> positions = record.positions().stream()
                .map(this::toPositionResponse)
                .toList();

        return new InvoiceResponse(
                record.id(),
                record.code(),
                record.title(),
                record.description(),
                record.issuedAtUtc(),
                record.customerId(),
                positions,
                AmountUtil.toAmount(record.totalCents())
        );
    }

    private InvoicePositionResponse toPositionResponse(InvoicePositionRecord position) {
        return new InvoicePositionResponse(position.description(), AmountUtil.toAmount(position.amountCents()));
    }
}
