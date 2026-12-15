-- ============================================================================
-- Edupack ERP - V49: Asset management
-- ============================================================================
-- Fixed-asset register with classification hierarchy, locations, maintenance
-- and disposal.

CREATE TABLE IF NOT EXISTS public.asset_classification (
    id BIGSERIAL PRIMARY KEY, active boolean DEFAULT true, created_by varchar(255),
    created_date timestamp(6) without time zone, deleted boolean DEFAULT false,
    last_modified_by varchar(255), last_modified_date timestamp(6) without time zone, version integer,
    code varchar(32), classification varchar(120) NOT NULL, notes varchar(500)
);

CREATE TABLE IF NOT EXISTS public.asset_category (
    id BIGSERIAL PRIMARY KEY, active boolean DEFAULT true, created_by varchar(255),
    created_date timestamp(6) without time zone, deleted boolean DEFAULT false,
    last_modified_by varchar(255), last_modified_date timestamp(6) without time zone, version integer,
    code varchar(32), category varchar(120) NOT NULL, notes varchar(500)
);

CREATE TABLE IF NOT EXISTS public.asset_type (
    id BIGSERIAL PRIMARY KEY, active boolean DEFAULT true, created_by varchar(255),
    created_date timestamp(6) without time zone, deleted boolean DEFAULT false,
    last_modified_by varchar(255), last_modified_date timestamp(6) without time zone, version integer,
    category_id bigint NOT NULL, code varchar(32), type_name varchar(120) NOT NULL, notes varchar(500),
    CONSTRAINT fk_asset_type_category FOREIGN KEY (category_id)
        REFERENCES public.asset_category (id) ON DELETE CASCADE
);

CREATE TABLE IF NOT EXISTS public.asset_group (
    id BIGSERIAL PRIMARY KEY, active boolean DEFAULT true, created_by varchar(255),
    created_date timestamp(6) without time zone, deleted boolean DEFAULT false,
    last_modified_by varchar(255), last_modified_date timestamp(6) without time zone, version integer,
    type_id bigint NOT NULL, code varchar(32), group_name varchar(120) NOT NULL, notes varchar(500),
    CONSTRAINT fk_asset_group_type FOREIGN KEY (type_id)
        REFERENCES public.asset_type (id) ON DELETE CASCADE
);

CREATE TABLE IF NOT EXISTS public.asset_location (
    id BIGSERIAL PRIMARY KEY, active boolean DEFAULT true, created_by varchar(255),
    created_date timestamp(6) without time zone, deleted boolean DEFAULT false,
    last_modified_by varchar(255), last_modified_date timestamp(6) without time zone, version integer,
    code varchar(32), location_name varchar(120) NOT NULL, area varchar(120), notes varchar(500)
);

CREATE TABLE IF NOT EXISTS public.asset (
    id BIGSERIAL PRIMARY KEY, active boolean DEFAULT true, created_by varchar(255),
    created_date timestamp(6) without time zone, deleted boolean DEFAULT false,
    last_modified_by varchar(255), last_modified_date timestamp(6) without time zone, version integer,
    asset_number varchar(64) NOT NULL, asset_name varchar(255) NOT NULL, serial_number varchar(120),
    classification_id bigint, group_id bigint, location_id bigint, condition varchar(32),
    manufacturer varchar(120), model varchar(120), value numeric(19,2), date_purchased date,
    status varchar(32), notes varchar(1000),
    CONSTRAINT fk_asset_classification FOREIGN KEY (classification_id)
        REFERENCES public.asset_classification (id) ON DELETE SET NULL,
    CONSTRAINT fk_asset_group FOREIGN KEY (group_id)
        REFERENCES public.asset_group (id) ON DELETE SET NULL,
    CONSTRAINT fk_asset_location FOREIGN KEY (location_id)
        REFERENCES public.asset_location (id) ON DELETE SET NULL
);

CREATE UNIQUE INDEX IF NOT EXISTS ux_asset_number ON public.asset (asset_number);
CREATE UNIQUE INDEX IF NOT EXISTS ux_asset_serial ON public.asset (serial_number);
CREATE INDEX IF NOT EXISTS ix_asset_status ON public.asset (status);
CREATE INDEX IF NOT EXISTS ix_asset_location ON public.asset (location_id);

CREATE TABLE IF NOT EXISTS public.asset_maintenance (
    id BIGSERIAL PRIMARY KEY, active boolean DEFAULT true, created_by varchar(255),
    created_date timestamp(6) without time zone, deleted boolean DEFAULT false,
    last_modified_by varchar(255), last_modified_date timestamp(6) without time zone, version integer,
    asset_id bigint NOT NULL, type varchar(32), notes varchar(500), date_maintained date,
    maintained_by varchar(120), cost numeric(19,4),
    CONSTRAINT fk_asset_maintenance_asset FOREIGN KEY (asset_id)
        REFERENCES public.asset (id) ON DELETE CASCADE
);

CREATE INDEX IF NOT EXISTS ix_asset_maintenance_asset ON public.asset_maintenance (asset_id);

CREATE TABLE IF NOT EXISTS public.asset_disposal (
    id BIGSERIAL PRIMARY KEY, active boolean DEFAULT true, created_by varchar(255),
    created_date timestamp(6) without time zone, deleted boolean DEFAULT false,
    last_modified_by varchar(255), last_modified_date timestamp(6) without time zone, version integer,
    asset_id bigint NOT NULL, date_disposed date, disposal_type varchar(64),
    reason varchar(500), disposer varchar(120), permission_path varchar(1000),
    CONSTRAINT fk_asset_disposal_asset FOREIGN KEY (asset_id)
        REFERENCES public.asset (id) ON DELETE CASCADE
);

CREATE INDEX IF NOT EXISTS ix_asset_disposal_asset ON public.asset_disposal (asset_id);
