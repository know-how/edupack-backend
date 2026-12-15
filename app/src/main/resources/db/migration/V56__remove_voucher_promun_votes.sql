-- ============================================================================
-- Edupack ERP - V56: Remove legacy Voucher Promun vote codes
-- ============================================================================
-- Voucher vote codes are now the shared financial vote lines
-- (finance_vote_line / finance_vote_ledger) used by Voucher, Virement and
-- Procurement. The old voucher-specific Promun vote table and the unused
-- Promun code field on finance_vote_line are no longer required.

ALTER TABLE public.finance_vote_line
    DROP COLUMN IF EXISTS voucher_promun_vote_code;

DROP TABLE IF EXISTS public.voucher_promun_vote;
