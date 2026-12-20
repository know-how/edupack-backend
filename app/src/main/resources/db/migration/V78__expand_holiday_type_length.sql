-- Expand holiday type names to accommodate managed holiday types
ALTER TABLE public.holiday_definitions
    ALTER COLUMN holiday_type TYPE character varying(120);
