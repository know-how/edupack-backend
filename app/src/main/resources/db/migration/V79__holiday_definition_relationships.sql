-- ============================================================================
-- V79: HolidayDefinition relationships to Country and HolidayType
-- ============================================================================
ALTER TABLE public.holiday_definitions ADD COLUMN IF NOT EXISTS country_id bigint;
ALTER TABLE public.holiday_definitions ADD COLUMN IF NOT EXISTS holiday_type_id bigint;

UPDATE public.holiday_definitions hd
SET country_id = c.id
FROM public.country c
WHERE c.code = hd.country_code AND c.deleted = false AND hd.country_id IS NULL;

UPDATE public.holiday_definitions hd
SET holiday_type_id = ht.id
FROM public.holiday_types ht
WHERE lower(ht.name) = lower(hd.holiday_type) AND ht.deleted = false AND hd.holiday_type_id IS NULL;

UPDATE public.holiday_definitions
SET country_id = (SELECT id FROM public.country WHERE code = 'ZW' AND deleted = false ORDER BY id LIMIT 1)
WHERE country_id IS NULL;

UPDATE public.holiday_definitions
SET holiday_type_id = (SELECT id FROM public.holiday_types WHERE deleted = false ORDER BY id LIMIT 1)
WHERE holiday_type_id IS NULL;

DROP INDEX IF EXISTS public.uk_holiday_def_country_name;
ALTER TABLE public.holiday_definitions DROP COLUMN IF EXISTS country_code;
ALTER TABLE public.holiday_definitions DROP COLUMN IF EXISTS holiday_type;

CREATE UNIQUE INDEX IF NOT EXISTS uk_holiday_def_country_id_name
    ON public.holiday_definitions (country_id, lower(name)) WHERE deleted = false;

DO $$
BEGIN
    IF NOT EXISTS (SELECT 1 FROM pg_constraint WHERE conname = 'fk_holiday_def_country') THEN
        ALTER TABLE public.holiday_definitions
            ADD CONSTRAINT fk_holiday_def_country FOREIGN KEY (country_id) REFERENCES public.country(id);
    END IF;
    IF NOT EXISTS (SELECT 1 FROM pg_constraint WHERE conname = 'fk_holiday_def_type') THEN
        ALTER TABLE public.holiday_definitions
            ADD CONSTRAINT fk_holiday_def_type FOREIGN KEY (holiday_type_id) REFERENCES public.holiday_types(id);
    END IF;
END $$;
