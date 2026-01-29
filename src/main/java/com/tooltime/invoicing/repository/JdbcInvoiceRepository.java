package com.tooltime.invoicing.repository;

import com.tooltime.invoicing.model.InvoicePositionRecord;
import com.tooltime.invoicing.model.InvoiceRecord;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public class JdbcInvoiceRepository implements InvoiceRepository {
    private final JdbcTemplate jdbcTemplate;

    public JdbcInvoiceRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    public void insertInvoice(InvoiceRecord record) {
        jdbcTemplate.update(
                "INSERT INTO invoices (id, code, title, description, issued_at, customer_id, amount_in_cents) " +
                        "VALUES (?, ?, ?, ?, ?, ?, ?)",
                record.id(),
                record.code(),
                record.title(),
                record.description(),
                record.issuedAtUtc(),
                record.customerId(),
                record.totalAmountCents()
        );

        List<InvoicePositionRecord> positions = record.positions();
        jdbcTemplate.batchUpdate(
                "INSERT INTO invoice_positions (id, invoice_id, description, amount_in_cents) VALUES (?, ?, ?, ?)",
                positions,
                positions.size(),
                (ps, position) -> {
                    ps.setObject(1, UUID.randomUUID());
                    ps.setObject(2, record.id());
                    ps.setString(3, position.description());
                    ps.setLong(4, position.amountCents());
                }
        );
    }

    @Override
    public Optional<InvoiceRecord> findById(UUID invoiceId) {
        List<InvoiceRecord> invoices = jdbcTemplate.query(
                "SELECT id, code, title, description, issued_at, customer_id, amount_in_cents " +
                        "FROM invoices WHERE id = ?",
                invoiceRowMapper(),
                invoiceId
        );

        if (invoices.isEmpty()) {
            return Optional.empty();
        }

        InvoiceRecord base = invoices.get(0);
        List<InvoicePositionRecord> positions = jdbcTemplate.query(
                "SELECT description, amount_in_cents FROM invoice_positions WHERE invoice_id = ? ORDER BY id",
                positionRowMapper(),
                invoiceId
        );

        return Optional.of(new InvoiceRecord(
                base.id(),
                base.code(),
                base.title(),
                base.description(),
                base.issuedAtUtc(),
                base.customerId(),
                base.totalAmountCents(),
                positions
        ));
    }

    @Override
    public long totalForCustomerBetween(UUID customerId, OffsetDateTime startInclusive, OffsetDateTime endExclusive) {
        return jdbcTemplate.queryForObject(
                "SELECT COALESCE(SUM(amount_in_cents), 0) FROM invoices " +
                        "WHERE customer_id = ? AND issued_at >= ? AND issued_at < ?",
                (rs, rowNum) -> rs.getLong(1),
                customerId,
                startInclusive,
                endExclusive
        );
    }

    private RowMapper<InvoiceRecord> invoiceRowMapper() {
        return (rs, rowNum) -> new InvoiceRecord(
                getUuid(rs, "id"),
                rs.getString("code"),
                rs.getString("title"),
                rs.getString("description"),
                rs.getObject("issued_at", OffsetDateTime.class),
                getUuid(rs, "customer_id"),
                rs.getLong("amount_in_cents"),
                List.of()
        );
    }

    private RowMapper<InvoicePositionRecord> positionRowMapper() {
        return (rs, rowNum) -> new InvoicePositionRecord(
                rs.getString("description"),
                rs.getLong("amount_in_cents")
        );
    }

    private UUID getUuid(ResultSet rs, String column) throws SQLException {
        return rs.getObject(column, UUID.class);
    }
}
