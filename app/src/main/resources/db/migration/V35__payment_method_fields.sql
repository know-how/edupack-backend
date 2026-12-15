-- ============================================================================
-- Edupack ERP - V35: Payment method configuration fields
-- ============================================================================
-- Persist the fields captured by the Payment Methods form instead of only the
-- name, description and currency.

ALTER TABLE public.payment_method
    ADD COLUMN IF NOT EXISTS type character varying(20) DEFAULT 'OFFLINE';
ALTER TABLE public.payment_method
    ADD COLUMN IF NOT EXISTS ledger_code character varying(40);
ALTER TABLE public.payment_method
    ADD COLUMN IF NOT EXISTS requires_reference boolean DEFAULT false;
ALTER TABLE public.payment_method
    ADD COLUMN IF NOT EXISTS requires_upload boolean DEFAULT false;
ALTER TABLE public.payment_method
    ADD COLUMN IF NOT EXISTS transaction_fee_type character varying(20) DEFAULT 'NONE';
ALTER TABLE public.payment_method
    ADD COLUMN IF NOT EXISTS transaction_fee_value numeric(19,4) DEFAULT 0;
