-- ============================================================================
-- Edupack ERP - V27: Finance operations extensions
-- ============================================================================
-- Lightweight records for modules that previously had no persistence layer:
-- payment-gateway transactions, fiscal receipts, payment plans and vouchers.
-- ============================================================================

CREATE TABLE IF NOT EXISTS public.payment_gateway_transaction (
    id                  BIGSERIAL PRIMARY KEY,
    active              boolean DEFAULT true,
    created_by          character varying(255),
    created_date        timestamp(6) without time zone,
    deleted             boolean DEFAULT false,
    last_modified_by    character varying(255),
    last_modified_date  timestamp(6) without time zone,
    version             integer,
    reference           character varying(64) NOT NULL,
    provider            character varying(80) NOT NULL,
    amount              numeric(19,4) NOT NULL,
    currency            character varying(8) NOT NULL DEFAULT 'USD',
    status              character varying(32) NOT NULL DEFAULT 'PENDING',
    customer_name       character varying(160),
    customer_email      character varying(160),
    description         character varying(500),
    transaction_date    date,
    gateway_reference   character varying(160),
    notes               character varying(500)
);

CREATE TABLE IF NOT EXISTS public.fiscal_receipt (
    id                  BIGSERIAL PRIMARY KEY,
    active              boolean DEFAULT true,
    created_by          character varying(255),
    created_date        timestamp(6) without time zone,
    deleted             boolean DEFAULT false,
    last_modified_by    character varying(255),
    last_modified_date  timestamp(6) without time zone,
    version             integer,
    receipt_number      character varying(64) NOT NULL,
    invoice_number      character varying(80),
    customer_name       character varying(160),
    amount              numeric(19,4) NOT NULL,
    tax_amount          numeric(19,4) DEFAULT 0,
    currency            character varying(8) NOT NULL DEFAULT 'USD',
    status              character varying(32) NOT NULL DEFAULT 'PENDING',
    issued_at           date,
    fiscal_device       character varying(120),
    fiscal_code         character varying(120),
    notes               character varying(500)
);

CREATE TABLE IF NOT EXISTS public.payment_plan_record (
    id                  BIGSERIAL PRIMARY KEY,
    active              boolean DEFAULT true,
    created_by          character varying(255),
    created_date        timestamp(6) without time zone,
    deleted             boolean DEFAULT false,
    last_modified_by    character varying(255),
    last_modified_date  timestamp(6) without time zone,
    version             integer,
    plan_number         character varying(64) NOT NULL,
    customer_name       character varying(160) NOT NULL,
    total_amount        numeric(19,4) NOT NULL,
    installment_amount  numeric(19,4) NOT NULL,
    currency            character varying(8) NOT NULL DEFAULT 'USD',
    start_date          date,
    end_date            date,
    status              character varying(32) NOT NULL DEFAULT 'DRAFT',
    notes               character varying(500)
);

CREATE TABLE IF NOT EXISTS public.finance_voucher (
    id                  BIGSERIAL PRIMARY KEY,
    active              boolean DEFAULT true,
    created_by          character varying(255),
    created_date        timestamp(6) without time zone,
    deleted             boolean DEFAULT false,
    last_modified_by    character varying(255),
    last_modified_date  timestamp(6) without time zone,
    version             integer,
    voucher_number      character varying(64) NOT NULL,
    voucher_type        character varying(32) NOT NULL,
    payee               character varying(160),
    amount              numeric(19,4) NOT NULL,
    currency            character varying(8) NOT NULL DEFAULT 'USD',
    status              character varying(32) NOT NULL DEFAULT 'DRAFT',
    voucher_date        date,
    narration           character varying(500) NOT NULL,
    notes               character varying(500)
);

CREATE UNIQUE INDEX IF NOT EXISTS uk_payment_gateway_transaction_reference
    ON public.payment_gateway_transaction (reference);
CREATE UNIQUE INDEX IF NOT EXISTS uk_fiscal_receipt_number
    ON public.fiscal_receipt (receipt_number);
CREATE UNIQUE INDEX IF NOT EXISTS uk_payment_plan_record_number
    ON public.payment_plan_record (plan_number);
CREATE UNIQUE INDEX IF NOT EXISTS uk_finance_voucher_number
    ON public.finance_voucher (voucher_number);
