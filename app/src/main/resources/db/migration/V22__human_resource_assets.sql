-- ============================================================================
-- Edupack ERP - V22: Human Resource asset register
-- ============================================================================
-- Employee assets (laptops, phones, tools, vehicles, ...) used by the HR
-- Asset Management screen.
--
-- Rules:
--   * NEVER edit this file once applied.
-- ============================================================================

CREATE TABLE IF NOT EXISTS public.human_resource_asset (
    id                  BIGSERIAL PRIMARY KEY,
    active              boolean DEFAULT true,
    created_by          character varying(255),
    created_date        timestamp(6) without time zone,
    deleted             boolean DEFAULT false,
    last_modified_by    character varying(255),
    last_modified_date  timestamp(6) without time zone,
    version             integer,
    name                character varying(255) NOT NULL,
    code                character varying(255) NOT NULL,
    serial_number       character varying(255),
    category            character varying(255),
    status              character varying(255) NOT NULL DEFAULT 'IN_USE',
    assigned_date       date,
    notes               character varying(1000),
    employee_id         bigint
);

CREATE UNIQUE INDEX IF NOT EXISTS uk_human_resource_asset_code
    ON public.human_resource_asset (code);

CREATE INDEX IF NOT EXISTS idx_human_resource_asset_employee
    ON public.human_resource_asset (employee_id);

DO $$
BEGIN
    IF NOT EXISTS (
        SELECT 1 FROM pg_constraint
        WHERE conname = 'fk_human_resource_asset_employee'
    ) THEN
        ALTER TABLE public.human_resource_asset
            ADD CONSTRAINT fk_human_resource_asset_employee
            FOREIGN KEY (employee_id) REFERENCES public.human_resource_employee (id);
    END IF;
END $$;
