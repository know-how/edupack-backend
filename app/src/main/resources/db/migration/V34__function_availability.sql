-- ============================================================================
-- Edupack ERP - V34: API function availability controls
-- ============================================================================
-- Administrators can put individual API functions into maintenance or disable
-- them. Disabled functions disappear from the permission matrix and group
-- permission pickers while remaining visible on the System Modules page.

ALTER TABLE public.route
    ADD COLUMN IF NOT EXISTS status character varying(20) NOT NULL DEFAULT 'ACTIVE';
ALTER TABLE public.route
    ADD COLUMN IF NOT EXISTS enabled boolean NOT NULL DEFAULT true;

UPDATE public.route SET status = 'ACTIVE' WHERE status IS NULL;
UPDATE public.route SET enabled = true WHERE enabled IS NULL;

CREATE INDEX IF NOT EXISTS idx_route_status ON public.route (status);
