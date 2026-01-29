package com.tooltime.invoicing.api.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;

public record CreateInvoiceRequest(
        @NotBlank String code,
        @NotBlank String title,
        String description,
        @NotNull OffsetDateTime issuedAt,
        @NotNull UUID customerId,
        @NotNull @Positive @Digits(integer = 12, fraction = 2) BigDecimal totalAmount,
        @NotEmpty @Valid List<InvoicePositionRequest> positions
) {
}
