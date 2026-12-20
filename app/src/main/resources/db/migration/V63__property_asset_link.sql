-- ============================================================================
-- Edupack ERP - V63: Property Management -> Asset Management linkage
-- ============================================================================
-- Property (land, buildings, infrastructure) becomes part of the fixed-asset
-- master with component accounting and construction-in-progress (CIP):
--   * property_detail.asset_id links to the main fixed-asset record
--   * property_component links component assets (roof, HVAC, lift...) 1-to-many
--   * asset.parent_asset_id models parent/child component hierarchy
--   * asset.construction_in_progress accumulates CIP costs until commissioning
--   * land is registered with depreciation method NONE (IAS 16 / IPSAS 17)
--   * 1550 Construction in Progress account + posting profile CIP account

-- ---------------------------------------------------------------------------
-- 1. Asset component hierarchy + construction in progress
-- ---------------------------------------------------------------------------
ALTER TABLE public.asset ADD COLUMN IF NOT EXISTS parent_asset_id bigint;
ALTER TABLE public.asset ADD COLUMN IF NOT EXISTS construction_in_progress boolean DEFAULT false;
ALTER TABLE public.asset ADD COLUMN IF NOT EXISTS commission_date date;

DO $$
BEGIN
    IF NOT EXISTS (SELECT 1 FROM pg_constraint WHERE conname = 'fk_asset_parent') THEN
        ALTER TABLE public.asset ADD CONSTRAINT fk_asset_parent
            FOREIGN KEY (parent_asset_id) REFERENCES public.asset (id) ON DELETE SET NULL;
    END IF;
END $$;

CREATE INDEX IF NOT EXISTS ix_asset_parent ON public.asset (parent_asset_id);

ALTER TABLE public.asset_posting_profile
    ADD COLUMN IF NOT EXISTS cip_account_number varchar(20) NOT NULL DEFAULT '1550';
UPDATE public.asset_posting_profile SET cip_account_number = '1550' WHERE cip_account_number IS NULL;

-- ---------------------------------------------------------------------------
-- 2. Property <-> Asset link, classification and accounting dimensions
-- ---------------------------------------------------------------------------
ALTER TABLE public.property_detail ADD COLUMN IF NOT EXISTS asset_id bigint;
ALTER TABLE public.property_detail ADD COLUMN IF NOT EXISTS property_type varchar(32) DEFAULT 'BUILDING';
ALTER TABLE public.property_detail ADD COLUMN IF NOT EXISTS campus_id bigint;
ALTER TABLE public.property_detail ADD COLUMN IF NOT EXISTS location_id bigint;
ALTER TABLE public.property_detail ADD COLUMN IF NOT EXISTS cost_center_id bigint;
ALTER TABLE public.property_detail ADD COLUMN IF NOT EXISTS department_id bigint;
ALTER TABLE public.property_detail ADD COLUMN IF NOT EXISTS fund_source varchar(32);
ALTER TABLE public.property_detail ADD COLUMN IF NOT EXISTS status varchar(32) DEFAULT 'IN_USE';

DO $$
BEGIN
    IF NOT EXISTS (SELECT 1 FROM pg_constraint WHERE conname = 'fk_property_asset') THEN
        ALTER TABLE public.property_detail ADD CONSTRAINT fk_property_asset
            FOREIGN KEY (asset_id) REFERENCES public.asset (id) ON DELETE SET NULL;
    END IF;
    IF NOT EXISTS (SELECT 1 FROM pg_constraint WHERE conname = 'fk_property_campus') THEN
        ALTER TABLE public.property_detail ADD CONSTRAINT fk_property_campus
            FOREIGN KEY (campus_id) REFERENCES public.campus (id) ON DELETE SET NULL;
    END IF;
    IF NOT EXISTS (SELECT 1 FROM pg_constraint WHERE conname = 'fk_property_location') THEN
        ALTER TABLE public.property_detail ADD CONSTRAINT fk_property_location
            FOREIGN KEY (location_id) REFERENCES public.asset_location (id) ON DELETE SET NULL;
    END IF;
    IF NOT EXISTS (SELECT 1 FROM pg_constraint WHERE conname = 'fk_property_cost_center') THEN
        ALTER TABLE public.property_detail ADD CONSTRAINT fk_property_cost_center
            FOREIGN KEY (cost_center_id) REFERENCES public.cost_center (id) ON DELETE SET NULL;
    END IF;
END $$;

CREATE UNIQUE INDEX IF NOT EXISTS ux_property_asset
    ON public.property_detail (asset_id) WHERE asset_id IS NOT NULL AND deleted = false;
CREATE INDEX IF NOT EXISTS ix_property_campus ON public.property_detail (campus_id);

-- ---------------------------------------------------------------------------
-- 3. Property components (1-to-many: one physical property -> many assets)
-- ---------------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS public.property_component (
    id                  BIGSERIAL PRIMARY KEY,
    active              boolean DEFAULT true,
    created_by          varchar(255),
    created_date        timestamp(6) without time zone,
    deleted             boolean DEFAULT false,
    last_modified_by    varchar(255),
    last_modified_date  timestamp(6) without time zone,
    version             integer,
    property_id         bigint NOT NULL,
    asset_id            bigint NOT NULL,
    component_name      varchar(160) NOT NULL,
    component_type      varchar(64),
    notes               varchar(500),
    CONSTRAINT fk_property_component_property FOREIGN KEY (property_id)
        REFERENCES public.property_detail (id) ON DELETE CASCADE,
    CONSTRAINT fk_property_component_asset FOREIGN KEY (asset_id)
        REFERENCES public.asset (id) ON DELETE CASCADE
);

CREATE INDEX IF NOT EXISTS ix_property_component_property ON public.property_component (property_id);
CREATE UNIQUE INDEX IF NOT EXISTS ux_property_component_asset
    ON public.property_component (asset_id) WHERE deleted = false;

-- ---------------------------------------------------------------------------
-- 4. Seed Construction in Progress account (1550) + ledger accounts
-- ---------------------------------------------------------------------------
INSERT INTO public.chart_of_accounts
    (account_number, account_name, account_type, normal_balance, description,
     is_postable, is_control, active, deleted)
SELECT '1550', 'Construction in Progress', 'ASSET', 'DEBIT',
       'Accumulated costs of assets under construction before commissioning',
       true, false, true, false
WHERE NOT EXISTS (SELECT 1 FROM public.chart_of_accounts c WHERE c.account_number = '1550');

UPDATE public.chart_of_accounts
   SET status = coalesce(status, 'ACTIVE'),
       financial_category_class_id = coalesce(financial_category_class_id,
           (SELECT id FROM public.finance_category_class WHERE name = 'Assets' LIMIT 1)),
       financial_category_sub_class_id = coalesce(financial_category_sub_class_id,
           (SELECT id FROM public.finance_category_sub_class WHERE name = 'Non-Current Assets' LIMIT 1)),
       financial_category_id = coalesce(financial_category_id,
           (SELECT id FROM public.finance_account_category WHERE name = 'Fixed Assets' LIMIT 1))
 WHERE account_number = '1550';

INSERT INTO public.ledger_account
    (account_number, account_name, account_type, normal_balance,
     opening_balance, current_balance, fiscal_year_id, parent_account_id, description)
SELECT c.account_number, c.account_name, c.account_type, c.normal_balance,
       0, 0, fy.id, c.id, c.description
FROM public.chart_of_accounts c
CROSS JOIN public.fiscal_year fy
WHERE fy.status = 'OPEN'
  AND c.account_number = '1550'
  AND NOT EXISTS (
      SELECT 1 FROM public.ledger_account la
      WHERE la.account_number = c.account_number AND la.fiscal_year_id = fy.id
  );

-- ---------------------------------------------------------------------------
-- 5. Seed property asset classification hierarchy
-- ---------------------------------------------------------------------------
INSERT INTO public.asset_classification
    (code, classification, notes, active, deleted, version, created_date, last_modified_date)
SELECT v.code, v.name, v.notes, true, false, 0, now(), now()
FROM (VALUES
    ('LAND', 'Land', 'Land parcels (not depreciated under IAS 16 / IPSAS 17)'),
    ('BLDG', 'Buildings', 'Buildings, structures and building components'),
    ('INFR', 'Infrastructure', 'Campus infrastructure and civil works'),
    ('PROP', 'Other Property', 'Other property interests')
) AS v(code, name, notes)
WHERE NOT EXISTS (
    SELECT 1 FROM public.asset_classification c WHERE upper(c.code) = v.code
);

INSERT INTO public.asset_category
    (code, category, notes, active, deleted, version, created_date, last_modified_date)
SELECT 'PROP', 'Property, Land & Buildings', 'Land, buildings and infrastructure', true, false, 0, now(), now()
WHERE NOT EXISTS (SELECT 1 FROM public.asset_category c WHERE upper(c.code) = 'PROP');

INSERT INTO public.asset_type
    (category_id, code, type_name, notes, active, deleted, version, created_date, last_modified_date)
SELECT c.id, 'PROP', 'Property', 'Property assets', true, false, 0, now(), now()
FROM public.asset_category c
WHERE upper(c.code) = 'PROP'
  AND NOT EXISTS (SELECT 1 FROM public.asset_type t WHERE upper(t.code) = 'PROP')
LIMIT 1;

INSERT INTO public.asset_group
    (type_id, code, group_name, notes, active, deleted, version, created_date, last_modified_date)
SELECT t.id, 'PROP-GEN', 'Property & Infrastructure', 'Default property asset group', true, false, 0, now(), now()
FROM public.asset_type t
WHERE upper(t.code) = 'PROP'
  AND NOT EXISTS (SELECT 1 FROM public.asset_group g WHERE upper(g.code) = 'PROP-GEN')
LIMIT 1;
