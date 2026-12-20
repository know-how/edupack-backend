-- ============================================================================
-- V76: Default/HQ country management and managed holiday types
-- ============================================================================
ALTER TABLE public.country
    ADD COLUMN IF NOT EXISTS default_country boolean NOT NULL DEFAULT false;

UPDATE public.country
SET default_country = true
WHERE code = 'ZW'
  AND deleted = false
  AND NOT EXISTS (
      SELECT 1 FROM public.country c WHERE c.default_country = true AND c.deleted = false
  );

UPDATE public.country
SET default_country = false
WHERE id IN (
    SELECT id FROM (
        SELECT id, row_number() OVER (ORDER BY id) AS rn
        FROM public.country
        WHERE default_country = true AND deleted = false
    ) ranked WHERE rn > 1
);

CREATE TABLE IF NOT EXISTS public.holiday_types (
    id BIGSERIAL PRIMARY KEY,
    created_by character varying(255),
    last_modified_by character varying(255),
    created_date timestamp without time zone,
    last_modified_date timestamp without time zone,
    version integer DEFAULT 0,
    deleted boolean DEFAULT false,
    active boolean DEFAULT true,
    tenant_id bigint DEFAULT 1,
    name character varying(120) NOT NULL,
    description character varying(500)
);

CREATE UNIQUE INDEX IF NOT EXISTS uk_holiday_types_name
    ON public.holiday_types (lower(name)) WHERE deleted = false;

ALTER TABLE public.holiday_definitions
    ALTER COLUMN holiday_type SET DEFAULT 'Public Holiday';

UPDATE public.holiday_definitions
SET holiday_type = CASE UPPER(TRIM(COALESCE(holiday_type, 'PUBLIC')))
    WHEN 'PUBLIC' THEN 'Public Holiday'
    WHEN 'GOVERNMENT' THEN 'Government Holiday'
    WHEN 'SCHOOL' THEN 'School Holiday'
    WHEN 'NATIONAL' THEN 'National Holiday'
    WHEN 'FEDERAL' THEN 'Federal Holiday'
    WHEN 'RELIGIOUS' THEN 'Religious Holiday'
    WHEN 'BANK_HOLIDAY' THEN 'Bank Holiday'
    WHEN 'OBSERVANCE' THEN 'Observance'
    WHEN 'INSTITUTIONAL' THEN 'Institutional Holiday'
    ELSE holiday_type
END
WHERE holiday_type IS NOT NULL;
