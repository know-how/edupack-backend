-- ============================================================================
-- Edupack ERP - V31: Cost-centre budget line scopes
-- ============================================================================
-- A budget line belongs to a fiscal year and cost centre/department and may
-- be scoped to procurement, voucher management or general operations.

ALTER TABLE public.finance_budget
    ADD COLUMN IF NOT EXISTS budget_type character varying(32) DEFAULT 'GENERAL';

UPDATE public.finance_budget SET budget_type = 'GENERAL' WHERE budget_type IS NULL;

CREATE INDEX IF NOT EXISTS idx_budget_type ON public.finance_budget (budget_type);
