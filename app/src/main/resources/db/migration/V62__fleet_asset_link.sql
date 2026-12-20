-- ============================================================================
-- Edupack ERP - V62: Fleet Management -> Asset Management linkage
-- ============================================================================
-- Vehicles become part of the single fixed-asset master:
--   * vehicle.asset_id links to the asset register (auto-capitalised)
--   * campus / location / cost centre / department / fund source mirror the
--     asset ownership dimensions and change only through the asset transfer
--     workflow
--   * fleet expenses can be expensed or capitalised through the asset ledger
--   * fleet asset classification hierarchy is seeded (Motor Vehicles / Fleet)

-- ---------------------------------------------------------------------------
-- 1. Vehicle <-> Asset link and ownership dimensions
-- ---------------------------------------------------------------------------
ALTER TABLE public.vehicle ADD COLUMN IF NOT EXISTS asset_id bigint;
ALTER TABLE public.vehicle ADD COLUMN IF NOT EXISTS campus_id bigint;
ALTER TABLE public.vehicle ADD COLUMN IF NOT EXISTS location_id bigint;
ALTER TABLE public.vehicle ADD COLUMN IF NOT EXISTS cost_center_id bigint;
ALTER TABLE public.vehicle ADD COLUMN IF NOT EXISTS department_id bigint;
ALTER TABLE public.vehicle ADD COLUMN IF NOT EXISTS fund_source varchar(32);

DO $$
BEGIN
    IF NOT EXISTS (SELECT 1 FROM pg_constraint WHERE conname = 'fk_vehicle_asset') THEN
        ALTER TABLE public.vehicle ADD CONSTRAINT fk_vehicle_asset
            FOREIGN KEY (asset_id) REFERENCES public.asset (id) ON DELETE SET NULL;
    END IF;
    IF NOT EXISTS (SELECT 1 FROM pg_constraint WHERE conname = 'fk_vehicle_campus') THEN
        ALTER TABLE public.vehicle ADD CONSTRAINT fk_vehicle_campus
            FOREIGN KEY (campus_id) REFERENCES public.campus (id) ON DELETE SET NULL;
    END IF;
    IF NOT EXISTS (SELECT 1 FROM pg_constraint WHERE conname = 'fk_vehicle_location') THEN
        ALTER TABLE public.vehicle ADD CONSTRAINT fk_vehicle_location
            FOREIGN KEY (location_id) REFERENCES public.asset_location (id) ON DELETE SET NULL;
    END IF;
    IF NOT EXISTS (SELECT 1 FROM pg_constraint WHERE conname = 'fk_vehicle_cost_center') THEN
        ALTER TABLE public.vehicle ADD CONSTRAINT fk_vehicle_cost_center
            FOREIGN KEY (cost_center_id) REFERENCES public.cost_center (id) ON DELETE SET NULL;
    END IF;
END $$;

CREATE UNIQUE INDEX IF NOT EXISTS ux_vehicle_asset
    ON public.vehicle (asset_id) WHERE asset_id IS NOT NULL AND deleted = false;
CREATE INDEX IF NOT EXISTS ix_vehicle_campus ON public.vehicle (campus_id);

-- ---------------------------------------------------------------------------
-- 2. Fleet expense -> asset maintenance / ledger link
-- ---------------------------------------------------------------------------
ALTER TABLE public.vehicle_expense ADD COLUMN IF NOT EXISTS capitalized boolean DEFAULT false;
ALTER TABLE public.vehicle_expense ADD COLUMN IF NOT EXISTS budget_id bigint;
ALTER TABLE public.vehicle_expense ADD COLUMN IF NOT EXISTS journal_entry_id bigint;
ALTER TABLE public.vehicle_expense ADD COLUMN IF NOT EXISTS asset_maintenance_id bigint;
ALTER TABLE public.vehicle_expense ADD COLUMN IF NOT EXISTS credit_account_number varchar(20);

-- ---------------------------------------------------------------------------
-- 3. Seed the fleet asset classification hierarchy (Motor Vehicles / Fleet)
-- ---------------------------------------------------------------------------
INSERT INTO public.asset_classification
    (code, classification, notes, active, deleted, version, created_date, last_modified_date)
SELECT 'MV', 'Motor Vehicles / Fleet',
       'Fleet vehicles capitalised as property, plant and equipment',
       true, false, 0, now(), now()
WHERE NOT EXISTS (
    SELECT 1 FROM public.asset_classification c WHERE upper(c.code) = 'MV'
);

INSERT INTO public.asset_category
    (code, category, notes, active, deleted, version, created_date, last_modified_date)
SELECT 'FLEET', 'Fleet & Vehicles',
       'Vehicles and fleet equipment', true, false, 0, now(), now()
WHERE NOT EXISTS (
    SELECT 1 FROM public.asset_category c WHERE upper(c.code) = 'FLEET'
);

INSERT INTO public.asset_type
    (category_id, code, type_name, notes, active, deleted, version, created_date, last_modified_date)
SELECT c.id, 'VEH', 'Vehicles',
       'Fleet vehicles', true, false, 0, now(), now()
FROM public.asset_category c
WHERE upper(c.code) = 'FLEET'
  AND NOT EXISTS (SELECT 1 FROM public.asset_type t WHERE upper(t.code) = 'VEH')
LIMIT 1;

INSERT INTO public.asset_group
    (type_id, code, group_name, notes, active, deleted, version, created_date, last_modified_date)
SELECT t.id, 'VEH-GEN', 'Fleet Vehicles',
       'Default fleet vehicle asset group', true, false, 0, now(), now()
FROM public.asset_type t
WHERE upper(t.code) = 'VEH'
  AND NOT EXISTS (SELECT 1 FROM public.asset_group g WHERE upper(g.code) = 'VEH-GEN')
LIMIT 1;
