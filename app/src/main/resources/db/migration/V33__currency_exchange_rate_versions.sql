-- ============================================================================
-- Edupack ERP - V33: Currency metadata and exchange-rate versioning
-- ============================================================================
-- Currencies keep their presentation metadata and current rate snapshot.
-- Every historical rate is retained in currency_exchange_rate so financial
-- transactions can reference the exact rate version used at posting time.

ALTER TABLE public.system_currency
    ADD COLUMN IF NOT EXISTS symbol character varying(12);
ALTER TABLE public.system_currency
    ADD COLUMN IF NOT EXISTS symbol_position character varying(10) DEFAULT 'BEFORE';
ALTER TABLE public.system_currency
    ADD COLUMN IF NOT EXISTS decimal_precision integer DEFAULT 2;
ALTER TABLE public.system_currency
    ADD COLUMN IF NOT EXISTS sub_unit_name character varying(40);
ALTER TABLE public.system_currency
    ADD COLUMN IF NOT EXISTS exchange_rate numeric(19,8) DEFAULT 1;
ALTER TABLE public.system_currency
    ADD COLUMN IF NOT EXISTS effective_date date;

CREATE TABLE IF NOT EXISTS public.currency_exchange_rate (
    id                  BIGSERIAL PRIMARY KEY,
    active              boolean DEFAULT true,
    created_by          character varying(255),
    created_date        timestamp(6) without time zone,
    deleted             boolean DEFAULT false,
    last_modified_by    character varying(255),
    last_modified_date  timestamp(6) without time zone,
    version             integer,
    currency_id         bigint NOT NULL,
    base_currency_code  character varying(8) NOT NULL DEFAULT 'USD',
    rate                numeric(19,8) NOT NULL,
    effective_date      date NOT NULL,
    version_label       character varying(32),
    status              character varying(20) NOT NULL DEFAULT 'ACTIVE',
    notes               character varying(500)
);

CREATE UNIQUE INDEX IF NOT EXISTS uk_currency_exchange_rate_date
    ON public.currency_exchange_rate (currency_id, effective_date);
CREATE INDEX IF NOT EXISTS idx_currency_exchange_rate_lookup
    ON public.currency_exchange_rate (currency_id, effective_date DESC);

ALTER TABLE public.journal_entry_line
    ADD COLUMN IF NOT EXISTS exchange_rate_version_id bigint;

ALTER TABLE public.finance_voucher
    ADD COLUMN IF NOT EXISTS exchange_rate numeric(19,8) DEFAULT 1;
ALTER TABLE public.finance_voucher
    ADD COLUMN IF NOT EXISTS base_amount numeric(19,4) DEFAULT 0;
ALTER TABLE public.finance_voucher
    ADD COLUMN IF NOT EXISTS exchange_rate_version_id bigint;

ALTER TABLE public.payment_gateway_transaction
    ADD COLUMN IF NOT EXISTS exchange_rate numeric(19,8) DEFAULT 1;
ALTER TABLE public.payment_gateway_transaction
    ADD COLUMN IF NOT EXISTS base_amount numeric(19,4) DEFAULT 0;
ALTER TABLE public.payment_gateway_transaction
    ADD COLUMN IF NOT EXISTS exchange_rate_version_id bigint;

ALTER TABLE public.payment_plan_record
    ADD COLUMN IF NOT EXISTS exchange_rate numeric(19,8) DEFAULT 1;
ALTER TABLE public.payment_plan_record
    ADD COLUMN IF NOT EXISTS base_amount numeric(19,4) DEFAULT 0;
ALTER TABLE public.payment_plan_record
    ADD COLUMN IF NOT EXISTS exchange_rate_version_id bigint;

ALTER TABLE public.fiscal_receipt
    ADD COLUMN IF NOT EXISTS exchange_rate numeric(19,8) DEFAULT 1;
ALTER TABLE public.fiscal_receipt
    ADD COLUMN IF NOT EXISTS base_amount numeric(19,4) DEFAULT 0;
ALTER TABLE public.fiscal_receipt
    ADD COLUMN IF NOT EXISTS exchange_rate_version_id bigint;

CREATE INDEX IF NOT EXISTS idx_jel_exchange_rate_version
    ON public.journal_entry_line (exchange_rate_version_id);
CREATE INDEX IF NOT EXISTS idx_voucher_exchange_rate_version
    ON public.finance_voucher (exchange_rate_version_id);
CREATE INDEX IF NOT EXISTS idx_gateway_exchange_rate_version
    ON public.payment_gateway_transaction (exchange_rate_version_id);
CREATE INDEX IF NOT EXISTS idx_plan_exchange_rate_version
    ON public.payment_plan_record (exchange_rate_version_id);
CREATE INDEX IF NOT EXISTS idx_fiscal_exchange_rate_version
    ON public.fiscal_receipt (exchange_rate_version_id);
