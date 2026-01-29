CREATE TABLE invoices (
    id UUID PRIMARY KEY,
    code VARCHAR(64) NOT NULL UNIQUE,
    title VARCHAR(255) NOT NULL,
    description VARCHAR(1000),
    issued_at TIMESTAMP WITH TIME ZONE NOT NULL,
    customer_id UUID NOT NULL,
    amount_in_cents BIGINT NOT NULL
);

CREATE INDEX idx_invoices_customer_issued_at
    ON invoices (customer_id, issued_at);

CREATE TABLE invoice_positions (
    id UUID PRIMARY KEY,
    invoice_id UUID NOT NULL,
    description VARCHAR(255) NOT NULL,
    amount_in_cents BIGINT NOT NULL,
    CONSTRAINT fk_invoice_positions_invoice
        FOREIGN KEY (invoice_id)
        REFERENCES invoices (id)
        ON DELETE CASCADE
);

CREATE INDEX idx_invoice_positions_invoice_id
    ON invoice_positions (invoice_id);
