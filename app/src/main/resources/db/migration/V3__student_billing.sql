-- ============================================================================
-- Edupack ERP - V3: Student Billing
-- ============================================================================
-- Student account -> invoice -> allocation -> journal (V2) model per
-- FINANCIAL_ARCHITECTURE.md. All money columns are NUMERIC(19,4).
-- All FKs target tables that exist in V1 (admission_student, users, campus)
-- or V2 (fiscal_year, ledger_account, journal_entry, chart_of_accounts,
-- cost_center).
-- ============================================================================

-- Student account: the subledger header per student.
CREATE TABLE student_account (
    id                  BIGSERIAL PRIMARY KEY,
    active              BOOLEAN NOT NULL DEFAULT true,
    deleted             BOOLEAN NOT NULL DEFAULT false,
    version             INTEGER,
    created_by          VARCHAR(255),
    created_date        TIMESTAMP(6),
    last_modified_by    VARCHAR(255),
    last_modified_date  TIMESTAMP(6),
    account_number      VARCHAR(50) NOT NULL,
    student_id          BIGINT NOT NULL,
    campus_id           BIGINT,
    currency            VARCHAR(3) NOT NULL DEFAULT 'USD',
    status              VARCHAR(20) NOT NULL DEFAULT 'ACTIVE',
    credit_limit        NUMERIC(19,4),
    CONSTRAINT uk_student_account_number UNIQUE (account_number),
    CONSTRAINT uk_student_account_student UNIQUE (student_id),
    CONSTRAINT ck_student_account_status CHECK (status IN ('ACTIVE', 'FROZEN', 'CLOSED')),
    CONSTRAINT fk_student_account_student FOREIGN KEY (student_id) REFERENCES admission_student (id),
    CONSTRAINT fk_student_account_campus FOREIGN KEY (campus_id) REFERENCES campus (id)
);

CREATE INDEX idx_student_account_student ON student_account (student_id);
CREATE INDEX idx_student_account_status ON student_account (status);

-- Billing run: a batch of invoices generated for a fee structure / period.
CREATE TABLE billing_run (
    id                  BIGSERIAL PRIMARY KEY,
    active              BOOLEAN NOT NULL DEFAULT true,
    deleted             BOOLEAN NOT NULL DEFAULT false,
    version             INTEGER,
    created_by          VARCHAR(255),
    created_date        TIMESTAMP(6),
    last_modified_by    VARCHAR(255),
    last_modified_date  TIMESTAMP(6),
    run_number          VARCHAR(50) NOT NULL,
    run_name            VARCHAR(255) NOT NULL,
    run_type            VARCHAR(30) NOT NULL,
    status              VARCHAR(20) NOT NULL DEFAULT 'DRAFT',
    fiscal_year_id      BIGINT NOT NULL,
    academic_year_id    BIGINT,
    program_id          BIGINT,
    run_date            DATE NOT NULL,
    operator_id         BIGINT,
    parameters_json     JSONB,
    summary_json        JSONB,
    CONSTRAINT uk_billing_run_number UNIQUE (run_number),
    CONSTRAINT ck_billing_run_type CHECK (run_type IN ('TUITION', 'HOSTEL', 'REGISTRATION', 'GRADUATION', 'LIBRARY', 'MANUAL', 'ALL')),
    CONSTRAINT ck_billing_run_status CHECK (status IN ('DRAFT', 'RUNNING', 'COMPLETED', 'PARTIAL', 'FAILED', 'REVERSED')),
    CONSTRAINT fk_billing_run_fiscal_year FOREIGN KEY (fiscal_year_id) REFERENCES fiscal_year (id),
    CONSTRAINT fk_billing_run_operator FOREIGN KEY (operator_id) REFERENCES users (id)
);

CREATE INDEX idx_billing_run_fiscal_year ON billing_run (fiscal_year_id);
CREATE INDEX idx_billing_run_status ON billing_run (status);

-- Invoice: billable charges for a student.
CREATE TABLE invoice (
    id                  BIGSERIAL PRIMARY KEY,
    active              BOOLEAN NOT NULL DEFAULT true,
    deleted             BOOLEAN NOT NULL DEFAULT false,
    version             INTEGER,
    created_by          VARCHAR(255),
    created_date        TIMESTAMP(6),
    last_modified_by    VARCHAR(255),
    last_modified_date  TIMESTAMP(6),
    invoice_number      VARCHAR(50) NOT NULL,
    student_account_id  BIGINT NOT NULL,
    billing_run_id      BIGINT,
    fiscal_year_id      BIGINT NOT NULL,
    invoice_date        DATE NOT NULL,
    due_date            DATE NOT NULL,
    currency            VARCHAR(3) NOT NULL DEFAULT 'USD',
    subtotal            NUMERIC(19,4) NOT NULL DEFAULT 0,
    discount_total      NUMERIC(19,4) NOT NULL DEFAULT 0,
    tax_total           NUMERIC(19,4) NOT NULL DEFAULT 0,
    total_amount        NUMERIC(19,4) NOT NULL DEFAULT 0,
    total_paid          NUMERIC(19,4) NOT NULL DEFAULT 0,
    total_credited      NUMERIC(19,4) NOT NULL DEFAULT 0,
    status              VARCHAR(20) NOT NULL DEFAULT 'DRAFT',
    issued_by           BIGINT,
    notes               TEXT,
    CONSTRAINT uk_invoice_number UNIQUE (invoice_number),
    CONSTRAINT ck_invoice_status CHECK (status IN ('DRAFT', 'ISSUED', 'PARTIALLY_PAID', 'PAID', 'VOID', 'CREDITED')),
    CONSTRAINT ck_invoice_amounts CHECK (subtotal >= 0 AND discount_total >= 0 AND tax_total >= 0 AND total_amount >= 0 AND total_paid >= 0 AND total_credited >= 0),
    CONSTRAINT ck_invoice_due_after_issue CHECK (due_date >= invoice_date),
    CONSTRAINT fk_invoice_student_account FOREIGN KEY (student_account_id) REFERENCES student_account (id),
    CONSTRAINT fk_invoice_billing_run FOREIGN KEY (billing_run_id) REFERENCES billing_run (id),
    CONSTRAINT fk_invoice_fiscal_year FOREIGN KEY (fiscal_year_id) REFERENCES fiscal_year (id),
    CONSTRAINT fk_invoice_issued_by FOREIGN KEY (issued_by) REFERENCES users (id)
);

CREATE INDEX idx_invoice_student_account ON invoice (student_account_id);
CREATE INDEX idx_invoice_billing_run ON invoice (billing_run_id);
CREATE INDEX idx_invoice_fiscal_year ON invoice (fiscal_year_id);
CREATE INDEX idx_invoice_status ON invoice (status);
CREATE INDEX idx_invoice_due_date ON invoice (due_date);
-- Billing-run idempotency guard: one invoice per student per run (architecture).
CREATE UNIQUE INDEX uk_invoice_run_student
    ON invoice (billing_run_id, student_account_id)
    WHERE billing_run_id IS NOT NULL AND deleted = false;

-- Invoice line: each charge on an invoice.
CREATE TABLE invoice_line (
    id                  BIGSERIAL PRIMARY KEY,
    active              BOOLEAN NOT NULL DEFAULT true,
    deleted             BOOLEAN NOT NULL DEFAULT false,
    version             INTEGER,
    created_by          VARCHAR(255),
    created_date        TIMESTAMP(6),
    last_modified_by    VARCHAR(255),
    last_modified_date  TIMESTAMP(6),
    invoice_id          BIGINT NOT NULL,
    fee_item_id         BIGINT,
    line_number         INTEGER NOT NULL,
    line_type           VARCHAR(30) NOT NULL DEFAULT 'OTHER',
    description         VARCHAR(500) NOT NULL,
    quantity            NUMERIC(19,4) NOT NULL DEFAULT 1,
    unit_amount         NUMERIC(19,4) NOT NULL DEFAULT 0,
    discount_amount     NUMERIC(19,4) NOT NULL DEFAULT 0,
    line_amount         NUMERIC(19,4) NOT NULL DEFAULT 0,
    gl_revenue_account_id BIGINT,
    cost_center_id      BIGINT,
    refundable          BOOLEAN NOT NULL DEFAULT false,
    CONSTRAINT ck_invoice_line_type CHECK (line_type IN ('TUITION', 'HOSTEL', 'REGISTRATION', 'GRADUATION', 'LIBRARY', 'LAB', 'OTHER')),
    CONSTRAINT ck_invoice_line_amounts CHECK (quantity >= 0 AND unit_amount >= 0 AND discount_amount >= 0 AND line_amount >= 0),
    CONSTRAINT ck_invoice_line_number CHECK (line_number > 0),
    CONSTRAINT fk_invoice_line_invoice FOREIGN KEY (invoice_id) REFERENCES invoice (id) ON DELETE CASCADE,
    CONSTRAINT fk_invoice_line_revenue_account FOREIGN KEY (gl_revenue_account_id) REFERENCES ledger_account (id),
    CONSTRAINT fk_invoice_line_cost_center FOREIGN KEY (cost_center_id) REFERENCES cost_center (id)
);

CREATE INDEX idx_invoice_line_invoice ON invoice_line (invoice_id);
CREATE INDEX idx_invoice_line_revenue_account ON invoice_line (gl_revenue_account_id);

-- Credit note: reverses overcharges / grants credits against an invoice.
CREATE TABLE credit_note (
    id                  BIGSERIAL PRIMARY KEY,
    active              BOOLEAN NOT NULL DEFAULT true,
    deleted             BOOLEAN NOT NULL DEFAULT false,
    version             INTEGER,
    created_by          VARCHAR(255),
    created_date        TIMESTAMP(6),
    last_modified_by    VARCHAR(255),
    last_modified_date  TIMESTAMP(6),
    credit_note_number  VARCHAR(50) NOT NULL,
    student_account_id  BIGINT NOT NULL,
    invoice_id          BIGINT,
    reason              VARCHAR(20) NOT NULL,
    note_date           DATE NOT NULL,
    currency            VARCHAR(3) NOT NULL DEFAULT 'USD',
    total_amount        NUMERIC(19,4) NOT NULL DEFAULT 0,
    status              VARCHAR(20) NOT NULL DEFAULT 'DRAFT',
    approved_by         BIGINT,
    journal_entry_id    BIGINT,
    CONSTRAINT uk_credit_note_number UNIQUE (credit_note_number),
    CONSTRAINT ck_credit_note_reason CHECK (reason IN ('OVERCHARGE', 'WITHDRAWAL', 'DISCOUNT', 'CORRECTION')),
    CONSTRAINT ck_credit_note_status CHECK (status IN ('DRAFT', 'APPROVED', 'POSTED', 'VOID', 'REVERSED')),
    CONSTRAINT ck_credit_note_amount CHECK (total_amount >= 0),
    CONSTRAINT fk_credit_note_student_account FOREIGN KEY (student_account_id) REFERENCES student_account (id),
    CONSTRAINT fk_credit_note_invoice FOREIGN KEY (invoice_id) REFERENCES invoice (id),
    CONSTRAINT fk_credit_note_approved_by FOREIGN KEY (approved_by) REFERENCES users (id),
    CONSTRAINT fk_credit_note_journal FOREIGN KEY (journal_entry_id) REFERENCES journal_entry (id)
);

CREATE INDEX idx_credit_note_student ON credit_note (student_account_id);
CREATE INDEX idx_credit_note_invoice ON credit_note (invoice_id);
CREATE INDEX idx_credit_note_status ON credit_note (status);

-- Debit note: undercharge corrections.
CREATE TABLE debit_note (
    id                  BIGSERIAL PRIMARY KEY,
    active              BOOLEAN NOT NULL DEFAULT true,
    deleted             BOOLEAN NOT NULL DEFAULT false,
    version             INTEGER,
    created_by          VARCHAR(255),
    created_date        TIMESTAMP(6),
    last_modified_by    VARCHAR(255),
    last_modified_date  TIMESTAMP(6),
    debit_note_number   VARCHAR(50) NOT NULL,
    student_account_id  BIGINT NOT NULL,
    invoice_id          BIGINT,
    reason              VARCHAR(20) NOT NULL,
    note_date           DATE NOT NULL,
    currency            VARCHAR(3) NOT NULL DEFAULT 'USD',
    total_amount        NUMERIC(19,4) NOT NULL DEFAULT 0,
    status              VARCHAR(20) NOT NULL DEFAULT 'DRAFT',
    approved_by         BIGINT,
    journal_entry_id    BIGINT,
    CONSTRAINT uk_debit_note_number UNIQUE (debit_note_number),
    CONSTRAINT ck_debit_note_reason CHECK (reason IN ('UNDERCHARGE', 'CORRECTION', 'PENALTY')),
    CONSTRAINT ck_debit_note_status CHECK (status IN ('DRAFT', 'APPROVED', 'POSTED', 'VOID', 'REVERSED')),
    CONSTRAINT ck_debit_note_amount CHECK (total_amount >= 0),
    CONSTRAINT fk_debit_note_student_account FOREIGN KEY (student_account_id) REFERENCES student_account (id),
    CONSTRAINT fk_debit_note_invoice FOREIGN KEY (invoice_id) REFERENCES invoice (id),
    CONSTRAINT fk_debit_note_approved_by FOREIGN KEY (approved_by) REFERENCES users (id),
    CONSTRAINT fk_debit_note_journal FOREIGN KEY (journal_entry_id) REFERENCES journal_entry (id)
);

CREATE INDEX idx_debit_note_student ON debit_note (student_account_id);
CREATE INDEX idx_debit_note_invoice ON debit_note (invoice_id);
CREATE INDEX idx_debit_note_status ON debit_note (status);

-- Payment allocation: how a receipt/payment is applied to invoices.
CREATE TABLE payment_allocation (
    id                  BIGSERIAL PRIMARY KEY,
    active              BOOLEAN NOT NULL DEFAULT true,
    deleted             BOOLEAN NOT NULL DEFAULT false,
    version             INTEGER,
    created_by          VARCHAR(255),
    created_date        TIMESTAMP(6),
    last_modified_by    VARCHAR(255),
    last_modified_date  TIMESTAMP(6),
    allocation_number   VARCHAR(50) NOT NULL,
    student_account_id  BIGINT NOT NULL,
    invoice_id          BIGINT,
    payment_method      VARCHAR(30) NOT NULL,
    payment_date        DATE NOT NULL,
    currency            VARCHAR(3) NOT NULL DEFAULT 'USD',
    amount              NUMERIC(19,4) NOT NULL DEFAULT 0,
    source_document_type VARCHAR(50),
    source_document_id  BIGINT,
    journal_entry_id    BIGINT,
    notes               VARCHAR(500),
    CONSTRAINT uk_payment_allocation_number UNIQUE (allocation_number),
    CONSTRAINT ck_payment_allocation_method CHECK (payment_method IN ('CASH', 'BANK_TRANSFER', 'POS', 'CARD', 'ECOCASH', 'ONEMONEY', 'ZIPIT', 'PAYNOW', 'MUKURU', 'OTHER')),
    CONSTRAINT ck_payment_allocation_amount CHECK (amount > 0),
    CONSTRAINT fk_payment_allocation_student_account FOREIGN KEY (student_account_id) REFERENCES student_account (id),
    CONSTRAINT fk_payment_allocation_invoice FOREIGN KEY (invoice_id) REFERENCES invoice (id),
    CONSTRAINT fk_payment_allocation_journal FOREIGN KEY (journal_entry_id) REFERENCES journal_entry (id)
);

CREATE INDEX idx_payment_allocation_student ON payment_allocation (student_account_id);
CREATE INDEX idx_payment_allocation_invoice ON payment_allocation (invoice_id);
CREATE INDEX idx_payment_allocation_method ON payment_allocation (payment_method);
-- Prevents allocating the same source payment twice.
CREATE UNIQUE INDEX uk_payment_allocation_source
    ON payment_allocation (source_document_type, source_document_id)
    WHERE source_document_id IS NOT NULL;

-- Student statement: generated snapshot per student account.
CREATE TABLE student_statement (
    id                  BIGSERIAL PRIMARY KEY,
    active              BOOLEAN NOT NULL DEFAULT true,
    deleted             BOOLEAN NOT NULL DEFAULT false,
    version             INTEGER,
    created_by          VARCHAR(255),
    created_date        TIMESTAMP(6),
    last_modified_by    VARCHAR(255),
    last_modified_date  TIMESTAMP(6),
    statement_number    VARCHAR(50) NOT NULL,
    student_account_id  BIGINT NOT NULL,
    period_start        DATE NOT NULL,
    period_end          DATE NOT NULL,
    opening_balance     NUMERIC(19,4) NOT NULL DEFAULT 0,
    charges_total       NUMERIC(19,4) NOT NULL DEFAULT 0,
    payments_total      NUMERIC(19,4) NOT NULL DEFAULT 0,
    credits_total       NUMERIC(19,4) NOT NULL DEFAULT 0,
    closing_balance     NUMERIC(19,4) NOT NULL DEFAULT 0,
    aging_json          JSONB,
    format              VARCHAR(10) NOT NULL DEFAULT 'PDF',
    generated_by        BIGINT,
    CONSTRAINT uk_statement_number UNIQUE (statement_number),
    CONSTRAINT ck_statement_format CHECK (format IN ('PDF', 'HTML')),
    CONSTRAINT ck_statement_dates CHECK (period_end >= period_start),
    CONSTRAINT fk_statement_student_account FOREIGN KEY (student_account_id) REFERENCES student_account (id),
    CONSTRAINT fk_statement_generated_by FOREIGN KEY (generated_by) REFERENCES users (id)
);

CREATE INDEX idx_statement_student ON student_statement (student_account_id, period_end DESC);
CREATE INDEX idx_statement_student_period ON student_statement (student_account_id);
