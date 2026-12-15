-- ============================================================================
-- Edupack ERP - V32: System module registry
-- ============================================================================
-- Stores administrator-controlled display and availability settings for the
-- application's desktop modules. Missing rows default to ACTIVE and visible.

CREATE TABLE IF NOT EXISTS public.system_module_registry (
    id                  BIGSERIAL PRIMARY KEY,
    active              boolean DEFAULT true,
    created_by          character varying(255),
    created_date        timestamp(6) without time zone,
    deleted             boolean DEFAULT false,
    last_modified_by    character varying(255),
    last_modified_date  timestamp(6) without time zone,
    version             integer,
    route               character varying(255) NOT NULL,
    display_name        character varying(255),
    category            character varying(120),
    status              character varying(20) NOT NULL DEFAULT 'ACTIVE',
    visible             boolean NOT NULL DEFAULT true
);

CREATE UNIQUE INDEX IF NOT EXISTS uk_system_module_registry_route
    ON public.system_module_registry (route);

CREATE INDEX IF NOT EXISTS idx_system_module_registry_status
    ON public.system_module_registry (status);
