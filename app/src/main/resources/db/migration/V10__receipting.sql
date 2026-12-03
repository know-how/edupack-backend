-- ============================================================================
-- Edupack ERP - V10: Receipting
-- ============================================================================
-- Receipts are the cashier-facing document that captures a payment against a
-- student account and allocates it across the student's invoices.
--
-- Design (per FINANCIAL_ARCHITECTURE.md):
--   * One receipt = ONE balanced journal (DR Bank 1200, CR Accounts Receivable
--     1100) posted through PostingService. The receipt carries the journal link.
--   * The receipt's allocation detail lives in V3 payment_allocation rows, now
--     linked back to the receipt via receipt_id. Each row records which invoice
--     was settled and for how much.
--   * The V3 partial unique index uk_payment_allocation_source prevented
--     allocating the same source payment twice, but a single receipt legitimately
--     allocates across several invoices — so it is replaced here by a plain
--     index, and double-posting is instead guarded by the receipt lifecycle
--     (a receipt is only ever posted once, GENERATED -> POSTED, atomically).
--
-- Status per CHECK: GENERATED | POSTED | CANCELLED | REFUNDED.
-- ============================================================================

CREATE TABLE receipt (
    id                  BIGSERIAL PRIMARY KEY,
    active              BOOLEAN NOT NULL DEFAULT true,
    deleted             BOOLEAN NOT NULL DEFAULT false,
    version             INTEGER,
    created_by          VARCHAR(255),
    created_date        TIMESTAMP(6),
    last_modified_by    VARCHAR(255),
    last_modified_date  TIMESTAMP(6),
    receipt_number      VARCHAR(50) NOT NULL,
    student_account_id  BIGINT NOT NULL,
    payer_name          VARCHAR(255),
    receipt_date        DATE NOT NULL,
    currency            VARCHAR(3) NOT NULL DEFAULT 'USD',
    total_amount        NUMERIC(19,4) NOT NULL DEFAULT 0,
    payment_method      VARCHAR(30) NOT NULL,
    payment_reference   VARCHAR(100),
    bank_deposit_account VARCHAR(100),
    status              VARCHAR(20) NOT NULL DEFAULT 'GENERATED',
    journal_entry_id    BIGINT,
    remarks             VARCHAR(500),
    CONSTRAINT uk_receipt_number UNIQUE (receipt_number),
    CONSTRAINT ck_receipt_status CHECK (status IN ('GENERATED', 'POSTED', 'CANCELLED', 'REFUNDED')),
    CONSTRAINT ck_receipt_method CHECK (payment_method IN ('CASH', 'BANK_TRANSFER', 'POS', 'CARD', 'ECOCASH', 'ONEMONEY', 'ZIPIT', 'PAYNOW', 'MUKURU', 'OTHER')),
    CONSTRAINT ck_receipt_amount CHECK (total_amount >= 0),
    CONSTRAINT fk_receipt_student_account FOREIGN KEY (student_account_id) REFERENCES student_account (id),
    CONSTRAINT fk_receipt_journal FOREIGN KEY (journal_entry_id) REFERENCES journal_entry (id)
);

CREATE INDEX idx_receipt_student ON receipt (student_account_id);
CREATE INDEX idx_receipt_date   ON receipt (receipt_date);
CREATE INDEX idx_receipt_status ON receipt (status);

-- Receipt allocation detail: link V3 payment_allocations back to the receipt.
ALTER TABLE payment_allocation ADD COLUMN receipt_id BIGINT;
ALTER TABLE payment_allocation
    ADD CONSTRAINT fk_payment_allocation_receipt FOREIGN KEY (receipt_id) REFERENCES receipt (id);
CREATE INDEX idx_payment_allocation_receipt ON payment_allocation (receipt_id);

-- Replace the V3 source-uniqueness guard with a plain index (see header note).
DROP INDEX IF EXISTS uk_payment_allocation_source;
CREATE INDEX idx_payment_allocation_source ON payment_allocation (source_document_type, source_document_id);
