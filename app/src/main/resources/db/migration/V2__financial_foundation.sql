-- ============================================================================
-- Edupack ERP - V2: Financial Foundation
-- ============================================================================
-- 1. Converts the 25 money columns (12 tables) from double precision to
--    NUMERIC(19,4) - the V1 baseline shipped them as DOUBLE (MySQL legacy).
-- 2. Creates the Financial schema:
--      chart_of_accounts, ledger_account, fiscal_year, cost_center,
--      journal_entry, journal_entry_line
-- with FKs, indexes and CHECK constraints per FINANCIAL_ARCHITECTURE.md.
--
-- Rules:
--   * NEVER edit this file once applied.
--   * Corresponding Java entities were changed Double -> BigDecimal with
--     @Column(precision = 19, scale = 4) so ddl-auto 'validate' passes.
-- ============================================================================

-- ---------------------------------------------------------------------------
-- PART 1 - MONEY COLUMN CONVERSION (double precision -> NUMERIC(19,4))
-- ---------------------------------------------------------------------------

ALTER TABLE human_resource_leave_ledger
    ALTER COLUMN debit TYPE NUMERIC(19,4),
    ALTER COLUMN credit TYPE NUMERIC(19,4),
    ALTER COLUMN running_balance TYPE NUMERIC(19,4);

ALTER TABLE human_resource_payroll_contribution
    ALTER COLUMN employee_amount TYPE NUMERIC(19,4),
    ALTER COLUMN company_amount TYPE NUMERIC(19,4);

ALTER TABLE human_resource_payroll_deduction
    ALTER COLUMN amount TYPE NUMERIC(19,4);

ALTER TABLE human_resource_payroll_item
    ALTER COLUMN amount TYPE NUMERIC(19,4);

ALTER TABLE human_resource_payroll_pay_component
    ALTER COLUMN calculation_value TYPE NUMERIC(19,4);

ALTER TABLE human_resource_payroll_pay_grade
    ALTER COLUMN minimum_salary TYPE NUMERIC(19,4),
    ALTER COLUMN maximum_salary TYPE NUMERIC(19,4);

ALTER TABLE human_resource_payroll_pay_rate
    ALTER COLUMN pay_rate TYPE NUMERIC(19,4);

ALTER TABLE human_resource_payroll_payslip
    ALTER COLUMN gross_earnings TYPE NUMERIC(19,4),
    ALTER COLUMN pre_tax_deductions TYPE NUMERIC(19,4),
    ALTER COLUMN taxable_income TYPE NUMERIC(19,4),
    ALTER COLUMN tax_amount TYPE NUMERIC(19,4),
    ALTER COLUMN post_tax_deductions TYPE NUMERIC(19,4),
    ALTER COLUMN net_pay TYPE NUMERIC(19,4),
    ALTER COLUMN total_contributions TYPE NUMERIC(19,4);

ALTER TABLE human_resource_payroll_tax_bracket
    ALTER COLUMN minimum_income TYPE NUMERIC(19,4),
    ALTER COLUMN maximum_income TYPE NUMERIC(19,4);

ALTER TABLE inventory_product
    ALTER COLUMN cost_price TYPE NUMERIC(19,4);

ALTER TABLE inventory_transaction
    ALTER COLUMN cost_price TYPE NUMERIC(19,4),
    ALTER COLUMN total_value TYPE NUMERIC(19,4);

ALTER TABLE inventory_valuation
    ALTER COLUMN cost_price TYPE NUMERIC(19,4),
    ALTER COLUMN total_value TYPE NUMERIC(19,4);

ALTER TABLE supplier_quotation
    ALTER COLUMN amount_quoted TYPE NUMERIC(19,4);

-- ---------------------------------------------------------------------------
-- PART 2 - FINANCIAL SCHEMA
-- ---------------------------------------------------------------------------

-- Fiscal year: controls which period a journal may be posted into.
CREATE TABLE fiscal_year (
    id                  BIGSERIAL PRIMARY KEY,
    active              BOOLEAN NOT NULL DEFAULT true,
    deleted             BOOLEAN NOT NULL DEFAULT false,
    version             INTEGER,
    created_by          VARCHAR(255),
    created_date        TIMESTAMP(6),
    last_modified_by    VARCHAR(255),
    last_modified_date  TIMESTAMP(6),
    year_name           VARCHAR(50) NOT NULL,
    start_date          DATE NOT NULL,
    end_date            DATE NOT NULL,
    status              VARCHAR(20) NOT NULL DEFAULT 'OPEN',
    CONSTRAINT uk_fiscal_year_name UNIQUE (year_name),
    CONSTRAINT ck_fiscal_year_status CHECK (status IN ('OPEN', 'CLOSED', 'PENDING')),
    CONSTRAINT ck_fiscal_year_dates CHECK (end_date >= start_date)
);

CREATE INDEX idx_fiscal_year_status ON fiscal_year (status);

-- Chart of accounts: the account master (categories + normal balance side).
CREATE TABLE chart_of_accounts (
    id                  BIGSERIAL PRIMARY KEY,
    active              BOOLEAN NOT NULL DEFAULT true,
    deleted             BOOLEAN NOT NULL DEFAULT false,
    version             INTEGER,
    created_by          VARCHAR(255),
    created_date        TIMESTAMP(6),
    last_modified_by    VARCHAR(255),
    last_modified_date  TIMESTAMP(6),
    account_number      VARCHAR(20) NOT NULL,
    account_name        VARCHAR(255) NOT NULL,
    account_type        VARCHAR(20) NOT NULL,
    normal_balance      VARCHAR(10) NOT NULL,
    description         VARCHAR(500),
    parent_account_id   BIGINT,
    CONSTRAINT uk_coa_account_number UNIQUE (account_number),
    CONSTRAINT ck_coa_type CHECK (account_type IN ('ASSET', 'LIABILITY', 'EQUITY', 'REVENUE', 'EXPENSE')),
    CONSTRAINT ck_coa_normal_balance CHECK (normal_balance IN ('DEBIT', 'CREDIT')),
    CONSTRAINT fk_coa_parent FOREIGN KEY (parent_account_id) REFERENCES chart_of_accounts (id)
);

CREATE INDEX idx_coa_type ON chart_of_accounts (account_type);
CREATE INDEX idx_coa_parent ON chart_of_accounts (parent_account_id);

-- Ledger account: operational account balances per fiscal year.
CREATE TABLE ledger_account (
    id                  BIGSERIAL PRIMARY KEY,
    active              BOOLEAN NOT NULL DEFAULT true,
    deleted             BOOLEAN NOT NULL DEFAULT false,
    version             INTEGER,
    created_by          VARCHAR(255),
    created_date        TIMESTAMP(6),
    last_modified_by    VARCHAR(255),
    last_modified_date  TIMESTAMP(6),
    account_number      VARCHAR(20) NOT NULL,
    account_name        VARCHAR(255) NOT NULL,
    account_type        VARCHAR(20) NOT NULL,
    normal_balance      VARCHAR(10) NOT NULL,
    opening_balance     NUMERIC(19,4) NOT NULL DEFAULT 0,
    current_balance     NUMERIC(19,4) NOT NULL DEFAULT 0,
    fiscal_year_id      BIGINT NOT NULL,
    parent_account_id   BIGINT,
    description         VARCHAR(500),
    CONSTRAINT uk_ledger_account_number UNIQUE (account_number, fiscal_year_id),
    CONSTRAINT ck_ledger_type CHECK (account_type IN ('ASSET', 'LIABILITY', 'EQUITY', 'REVENUE', 'EXPENSE')),
    CONSTRAINT ck_ledger_normal_balance CHECK (normal_balance IN ('DEBIT', 'CREDIT')),
    CONSTRAINT fk_ledger_fiscal_year FOREIGN KEY (fiscal_year_id) REFERENCES fiscal_year (id),
    CONSTRAINT fk_ledger_parent FOREIGN KEY (parent_account_id) REFERENCES chart_of_accounts (id)
);

CREATE INDEX idx_ledger_fiscal_year ON ledger_account (fiscal_year_id);
CREATE INDEX idx_ledger_type ON ledger_account (account_type);

-- Cost center: departmental / program attribution.
CREATE TABLE cost_center (
    id                  BIGSERIAL PRIMARY KEY,
    active              BOOLEAN NOT NULL DEFAULT true,
    deleted             BOOLEAN NOT NULL DEFAULT false,
    version             INTEGER,
    created_by          VARCHAR(255),
    created_date        TIMESTAMP(6),
    last_modified_by    VARCHAR(255),
    last_modified_date  TIMESTAMP(6),
    code                VARCHAR(50) NOT NULL,
    name                VARCHAR(255) NOT NULL,
    description         VARCHAR(500),
    CONSTRAINT uk_cost_center_code UNIQUE (code)
);

-- Journal entry: one balanced journal per posting event.
CREATE TABLE journal_entry (
    id                  BIGSERIAL PRIMARY KEY,
    active              BOOLEAN NOT NULL DEFAULT true,
    deleted             BOOLEAN NOT NULL DEFAULT false,
    version             INTEGER,
    created_by          VARCHAR(255),
    created_date        TIMESTAMP(6),
    last_modified_by    VARCHAR(255),
    last_modified_date  TIMESTAMP(6),
    entry_number        VARCHAR(50) NOT NULL,
    entry_date          DATE NOT NULL,
    description         VARCHAR(500) NOT NULL,
    status              VARCHAR(20) NOT NULL DEFAULT 'DRAFT',
    fiscal_year_id      BIGINT NOT NULL,
    source_document_type VARCHAR(50),
    source_document_id  BIGINT,
    reversed_by_journal_id BIGINT,
    CONSTRAINT uk_journal_entry_number UNIQUE (entry_number),
    CONSTRAINT ck_journal_status CHECK (status IN ('DRAFT', 'PENDING_APPROVAL', 'APPROVED', 'POSTED', 'REVERSED')),
    CONSTRAINT fk_journal_fiscal_year FOREIGN KEY (fiscal_year_id) REFERENCES fiscal_year (id),
    CONSTRAINT fk_journal_reversed_by FOREIGN KEY (reversed_by_journal_id) REFERENCES journal_entry (id)
);

CREATE INDEX idx_journal_fiscal_year ON journal_entry (fiscal_year_id);
CREATE INDEX idx_journal_status ON journal_entry (status);
CREATE INDEX idx_journal_source ON journal_entry (source_document_type, source_document_id);
-- Prevents double-posting of the same source document (per architecture).
CREATE UNIQUE INDEX uk_journal_source_posted
    ON journal_entry (source_document_type, source_document_id)
    WHERE status = 'POSTED' AND source_document_id IS NOT NULL;

-- Journal entry line: one leg per row (debit XOR credit).
CREATE TABLE journal_entry_line (
    id                  BIGSERIAL PRIMARY KEY,
    active              BOOLEAN NOT NULL DEFAULT true,
    deleted             BOOLEAN NOT NULL DEFAULT false,
    version             INTEGER,
    created_by          VARCHAR(255),
    created_date        TIMESTAMP(6),
    last_modified_by    VARCHAR(255),
    last_modified_date  TIMESTAMP(6),
    journal_entry_id    BIGINT NOT NULL,
    ledger_account_id   BIGINT NOT NULL,
    cost_center_id      BIGINT,
    line_number         INTEGER NOT NULL,
    debit_amount        NUMERIC(19,4) NOT NULL DEFAULT 0,
    credit_amount       NUMERIC(19,4) NOT NULL DEFAULT 0,
    narration           VARCHAR(500),
    CONSTRAINT fk_jel_journal FOREIGN KEY (journal_entry_id) REFERENCES journal_entry (id) ON DELETE CASCADE,
    CONSTRAINT fk_jel_ledger_account FOREIGN KEY (ledger_account_id) REFERENCES ledger_account (id),
    CONSTRAINT fk_jel_cost_center FOREIGN KEY (cost_center_id) REFERENCES cost_center (id),
    CONSTRAINT ck_jel_amounts_non_negative CHECK (debit_amount >= 0 AND credit_amount >= 0),
    CONSTRAINT ck_jel_one_leg CHECK ((debit_amount > 0 AND credit_amount = 0) OR (debit_amount = 0 AND credit_amount > 0)),
    CONSTRAINT ck_jel_line_number CHECK (line_number > 0)
);

CREATE INDEX idx_jel_journal ON journal_entry_line (journal_entry_id);
CREATE INDEX idx_jel_ledger_account ON journal_entry_line (ledger_account_id);
CREATE INDEX idx_jel_cost_center ON journal_entry_line (cost_center_id);
CREATE INDEX idx_jel_line ON journal_entry_line (journal_entry_id, line_number);
