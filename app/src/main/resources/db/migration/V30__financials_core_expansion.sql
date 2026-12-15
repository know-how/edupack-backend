-- ============================================================================
-- Edupack ERP - V30: Financials core expansion
-- ============================================================================
-- Periods, account controls, idempotent journals, balances, posting rules,
-- posting exceptions, treasury, budgets and fixed-asset depreciation.
-- ============================================================================

ALTER TABLE public.chart_of_accounts
    ADD COLUMN IF NOT EXISTS is_postable boolean DEFAULT true;
ALTER TABLE public.chart_of_accounts
    ADD COLUMN IF NOT EXISTS currency character varying(8);
ALTER TABLE public.chart_of_accounts
    ADD COLUMN IF NOT EXISTS is_control boolean DEFAULT false;

ALTER TABLE public.journal_entry
    ADD COLUMN IF NOT EXISTS entry_type character varying(32) DEFAULT 'MANUAL';
ALTER TABLE public.journal_entry
    ADD COLUMN IF NOT EXISTS fiscal_period_id bigint;
ALTER TABLE public.journal_entry
    ADD COLUMN IF NOT EXISTS narration character varying(1000);
ALTER TABLE public.journal_entry
    ADD COLUMN IF NOT EXISTS idempotency_key character varying(160);
ALTER TABLE public.journal_entry
    ADD COLUMN IF NOT EXISTS reversal_of_id bigint;
ALTER TABLE public.journal_entry
    ADD COLUMN IF NOT EXISTS approved_by character varying(255);
ALTER TABLE public.journal_entry
    ADD COLUMN IF NOT EXISTS posted_at timestamp(6) without time zone;

ALTER TABLE public.journal_entry_line
    ADD COLUMN IF NOT EXISTS currency character varying(8) DEFAULT 'USD';
ALTER TABLE public.journal_entry_line
    ADD COLUMN IF NOT EXISTS fx_rate numeric(19,8) DEFAULT 1;
ALTER TABLE public.journal_entry_line
    ADD COLUMN IF NOT EXISTS base_debit numeric(19,4) DEFAULT 0;
ALTER TABLE public.journal_entry_line
    ADD COLUMN IF NOT EXISTS base_credit numeric(19,4) DEFAULT 0;
ALTER TABLE public.journal_entry_line
    ADD COLUMN IF NOT EXISTS campus_id bigint;

CREATE UNIQUE INDEX IF NOT EXISTS uk_journal_idempotency
    ON public.journal_entry (idempotency_key)
    WHERE idempotency_key IS NOT NULL;

CREATE TABLE IF NOT EXISTS public.fiscal_period (
    id                  BIGSERIAL PRIMARY KEY,
    active              boolean DEFAULT true,
    created_by          character varying(255),
    created_date        timestamp(6) without time zone,
    deleted             boolean DEFAULT false,
    last_modified_by    character varying(255),
    last_modified_date  timestamp(6) without time zone,
    version             integer,
    fiscal_year_id      bigint NOT NULL,
    name                character varying(120) NOT NULL,
    start_date          date NOT NULL,
    end_date            date NOT NULL,
    status              character varying(20) NOT NULL DEFAULT 'OPEN',
    locked_by           character varying(255),
    locked_date         timestamp(6) without time zone
);

CREATE UNIQUE INDEX IF NOT EXISTS uk_fiscal_period_year_name
    ON public.fiscal_period (fiscal_year_id, name);

CREATE TABLE IF NOT EXISTS public.account_balance (
    id                  BIGSERIAL PRIMARY KEY,
    active              boolean DEFAULT true,
    created_by          character varying(255),
    created_date        timestamp(6) without time zone,
    deleted             boolean DEFAULT false,
    last_modified_by    character varying(255),
    last_modified_date  timestamp(6) without time zone,
    version             integer,
    account_id          bigint NOT NULL,
    period_id           bigint NOT NULL,
    campus_id           bigint,
    debit_total         numeric(19,4) NOT NULL DEFAULT 0,
    credit_total        numeric(19,4) NOT NULL DEFAULT 0,
    closing_balance     numeric(19,4) NOT NULL DEFAULT 0,
    currency            character varying(8) DEFAULT 'USD'
);

CREATE UNIQUE INDEX IF NOT EXISTS uk_account_balance_scope
    ON public.account_balance (account_id, period_id, campus_id);

CREATE TABLE IF NOT EXISTS public.posting_rule (
    id                  BIGSERIAL PRIMARY KEY,
    active              boolean DEFAULT true,
    created_by          character varying(255),
    created_date        timestamp(6) without time zone,
    deleted             boolean DEFAULT false,
    last_modified_by    character varying(255),
    last_modified_date  timestamp(6) without time zone,
    version             integer,
    event_type          character varying(80) NOT NULL,
    condition_expression character varying(500),
    debit_account_number character varying(20) NOT NULL,
    credit_account_number character varying(20) NOT NULL,
    priority            integer DEFAULT 100,
    active_rule         boolean DEFAULT true
);

CREATE TABLE IF NOT EXISTS public.posting_exception (
    id                  BIGSERIAL PRIMARY KEY,
    active              boolean DEFAULT true,
    created_by          character varying(255),
    created_date        timestamp(6) without time zone,
    deleted             boolean DEFAULT false,
    last_modified_by    character varying(255),
    last_modified_date  timestamp(6) without time zone,
    version             integer,
    event_type          character varying(80),
    source_module       character varying(80),
    source_doc_id       bigint,
    payload             text,
    error_message       character varying(1000),
    status              character varying(32) NOT NULL DEFAULT 'OPEN',
    resolved_by         character varying(255),
    resolved_at         timestamp(6) without time zone
);

CREATE TABLE IF NOT EXISTS public.bank_account (
    id                  BIGSERIAL PRIMARY KEY,
    active              boolean DEFAULT true,
    created_by          character varying(255),
    created_date        timestamp(6) without time zone,
    deleted             boolean DEFAULT false,
    last_modified_by    character varying(255),
    last_modified_date  timestamp(6) without time zone,
    version             integer,
    name                character varying(160) NOT NULL,
    account_number      character varying(80) NOT NULL,
    bank_name           character varying(160),
    ledger_account_number character varying(20),
    currency            character varying(8) DEFAULT 'USD',
    opening_balance     numeric(19,4) DEFAULT 0,
    current_balance     numeric(19,4) DEFAULT 0,
    status              character varying(32) DEFAULT 'ACTIVE'
);

CREATE TABLE IF NOT EXISTS public.bank_statement_line (
    id                  BIGSERIAL PRIMARY KEY,
    active              boolean DEFAULT true,
    created_by          character varying(255),
    created_date        timestamp(6) without time zone,
    deleted             boolean DEFAULT false,
    last_modified_by    character varying(255),
    last_modified_date  timestamp(6) without time zone,
    version             integer,
    bank_account_id     bigint NOT NULL,
    statement_date      date,
    reference           character varying(120),
    description         character varying(500),
    debit_amount        numeric(19,4) DEFAULT 0,
    credit_amount       numeric(19,4) DEFAULT 0,
    matched             boolean DEFAULT false,
    matched_journal_line_id bigint
);

CREATE TABLE IF NOT EXISTS public.finance_budget (
    id                  BIGSERIAL PRIMARY KEY,
    active              boolean DEFAULT true,
    created_by          character varying(255),
    created_date        timestamp(6) without time zone,
    deleted             boolean DEFAULT false,
    last_modified_by    character varying(255),
    last_modified_date  timestamp(6) without time zone,
    version             integer,
    fiscal_year_id      bigint NOT NULL,
    cost_center_id      bigint,
    department_id       bigint,
    account_number      character varying(20),
    name                character varying(255) NOT NULL,
    budget_amount       numeric(19,4) NOT NULL DEFAULT 0,
    consumed_amount     numeric(19,4) NOT NULL DEFAULT 0,
    currency            character varying(8) DEFAULT 'USD',
    status              character varying(32) DEFAULT 'ACTIVE'
);

CREATE TABLE IF NOT EXISTS public.fixed_asset (
    id                  BIGSERIAL PRIMARY KEY,
    active              boolean DEFAULT true,
    created_by          character varying(255),
    created_date        timestamp(6) without time zone,
    deleted             boolean DEFAULT false,
    last_modified_by    character varying(255),
    last_modified_date  timestamp(6) without time zone,
    version             integer,
    asset_code          character varying(64) NOT NULL,
    name                character varying(255) NOT NULL,
    category            character varying(120),
    acquisition_date    date,
    acquisition_cost    numeric(19,4) NOT NULL DEFAULT 0,
    salvage_value       numeric(19,4) DEFAULT 0,
    useful_life_months  integer NOT NULL DEFAULT 60,
    depreciation_method character varying(32) DEFAULT 'STRAIGHT_LINE',
    accumulated_depreciation numeric(19,4) DEFAULT 0,
    book_value          numeric(19,4) DEFAULT 0,
    last_depreciation_date date,
    cost_center_id      bigint,
    status              character varying(32) DEFAULT 'ACTIVE'
);

CREATE UNIQUE INDEX IF NOT EXISTS uk_bank_account_number ON public.bank_account (account_number);
CREATE UNIQUE INDEX IF NOT EXISTS uk_fixed_asset_code ON public.fixed_asset (asset_code);
CREATE INDEX IF NOT EXISTS idx_budget_year ON public.finance_budget (fiscal_year_id);
CREATE INDEX IF NOT EXISTS idx_budget_cost_center ON public.finance_budget (cost_center_id);

DO $$
BEGIN
    IF NOT EXISTS (SELECT 1 FROM pg_constraint WHERE conname = 'fk_fiscal_period_year') THEN
        ALTER TABLE public.fiscal_period ADD CONSTRAINT fk_fiscal_period_year
            FOREIGN KEY (fiscal_year_id) REFERENCES public.fiscal_year (id);
    END IF;
    IF NOT EXISTS (SELECT 1 FROM pg_constraint WHERE conname = 'fk_journal_period') THEN
        ALTER TABLE public.journal_entry ADD CONSTRAINT fk_journal_period
            FOREIGN KEY (fiscal_period_id) REFERENCES public.fiscal_period (id);
    END IF;
    IF NOT EXISTS (SELECT 1 FROM pg_constraint WHERE conname = 'fk_journal_reversal_of') THEN
        ALTER TABLE public.journal_entry ADD CONSTRAINT fk_journal_reversal_of
            FOREIGN KEY (reversal_of_id) REFERENCES public.journal_entry (id);
    END IF;
    IF NOT EXISTS (SELECT 1 FROM pg_constraint WHERE conname = 'fk_account_balance_account') THEN
        ALTER TABLE public.account_balance ADD CONSTRAINT fk_account_balance_account
            FOREIGN KEY (account_id) REFERENCES public.chart_of_accounts (id);
    END IF;
    IF NOT EXISTS (SELECT 1 FROM pg_constraint WHERE conname = 'fk_account_balance_period') THEN
        ALTER TABLE public.account_balance ADD CONSTRAINT fk_account_balance_period
            FOREIGN KEY (period_id) REFERENCES public.fiscal_period (id);
    END IF;
    IF NOT EXISTS (SELECT 1 FROM pg_constraint WHERE conname = 'fk_bank_statement_account') THEN
        ALTER TABLE public.bank_statement_line ADD CONSTRAINT fk_bank_statement_account
            FOREIGN KEY (bank_account_id) REFERENCES public.bank_account (id);
    END IF;
    IF NOT EXISTS (SELECT 1 FROM pg_constraint WHERE conname = 'fk_budget_year') THEN
        ALTER TABLE public.finance_budget ADD CONSTRAINT fk_budget_year
            FOREIGN KEY (fiscal_year_id) REFERENCES public.fiscal_year (id);
    END IF;
    IF NOT EXISTS (SELECT 1 FROM pg_constraint WHERE conname = 'fk_budget_cost_center') THEN
        ALTER TABLE public.finance_budget ADD CONSTRAINT fk_budget_cost_center
            FOREIGN KEY (cost_center_id) REFERENCES public.cost_center (id);
    END IF;
    IF NOT EXISTS (SELECT 1 FROM pg_constraint WHERE conname = 'fk_fixed_asset_cost_center') THEN
        ALTER TABLE public.fixed_asset ADD CONSTRAINT fk_fixed_asset_cost_center
            FOREIGN KEY (cost_center_id) REFERENCES public.cost_center (id);
    END IF;
END $$;

INSERT INTO public.chart_of_accounts
    (account_number, account_name, account_type, normal_balance, description, is_postable, is_control, active, deleted)
SELECT * FROM (VALUES
    ('1000', 'Assets', 'ASSET', 'DEBIT', 'Control total for assets', false, false, true, false),
    ('1100', 'Cash and Bank', 'ASSET', 'DEBIT', 'Cash and bank control', true, false, true, false),
    ('1200', 'Student Receivables', 'ASSET', 'DEBIT', 'Student fee receivables control', true, true, true, false),
    ('1300', 'Gateway Clearing', 'ASSET', 'DEBIT', 'Online payment clearing account', true, true, true, false),
    ('2000', 'Liabilities', 'LIABILITY', 'CREDIT', 'Control total for liabilities', false, false, true, false),
    ('2100', 'Accounts Payable', 'LIABILITY', 'CREDIT', 'Supplier payables control', true, true, true, false),
    ('2200', 'Unallocated Receipts', 'LIABILITY', 'CREDIT', 'Receipts awaiting allocation', true, true, true, false),
    ('2300', 'Deferred Income', 'LIABILITY', 'CREDIT', 'Income received in advance', true, true, true, false),
    ('3000', 'Accumulated Fund', 'EQUITY', 'CREDIT', 'Institutional accumulated fund', true, false, true, false),
    ('4000', 'Income', 'REVENUE', 'CREDIT', 'Control total for income', false, false, true, false),
    ('4100', 'Tuition Income', 'REVENUE', 'CREDIT', 'Tuition fee income', true, false, true, false),
    ('5000', 'Expenses', 'EXPENSE', 'DEBIT', 'Control total for expenses', false, false, true, false),
    ('5100', 'Bursary Expense', 'EXPENSE', 'DEBIT', 'Student bursary expense', true, true, true, false),
    ('5200', 'Depreciation Expense', 'EXPENSE', 'DEBIT', 'Fixed asset depreciation', true, false, true, false),
    ('5300', 'GRNI', 'EXPENSE', 'DEBIT', 'Goods received not invoiced', true, true, true, false),
    ('5400', 'FX Gain/Loss', 'EXPENSE', 'DEBIT', 'Foreign exchange gains and losses', true, true, true, false)
) AS v(account_number, account_name, account_type, normal_balance, description, is_postable, is_control, active, deleted)
WHERE NOT EXISTS (
    SELECT 1 FROM public.chart_of_accounts c WHERE c.account_number = v.account_number
);
