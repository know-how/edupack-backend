-- ============================================================================
-- Edupack ERP - V36: Country ISO code
-- ============================================================================
-- The country form captures a 2-character ISO code; persist it.

ALTER TABLE public.country
    ADD COLUMN IF NOT EXISTS code character varying(2);

CREATE UNIQUE INDEX IF NOT EXISTS uk_country_code
    ON public.country (code)
    WHERE code IS NOT NULL AND deleted = false;
