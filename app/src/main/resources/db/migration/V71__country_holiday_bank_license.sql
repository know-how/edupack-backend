-- ============================================================================
-- V71: Multi-country parameters, country holidays, bank/payment links and
--      Edupack account institute licensing
-- ============================================================================
ALTER TABLE public.country ADD COLUMN IF NOT EXISTS dial_code character varying(10);
ALTER TABLE public.country ADD COLUMN IF NOT EXISTS currency_code character varying(3);
ALTER TABLE public.country ADD COLUMN IF NOT EXISTS currency_name character varying(100);
ALTER TABLE public.country ADD COLUMN IF NOT EXISTS region character varying(100);

ALTER TABLE public.banks ADD COLUMN IF NOT EXISTS country_code character varying(2);
ALTER TABLE public.banks ADD COLUMN IF NOT EXISTS currency_id bigint;
ALTER TABLE public.banks ADD COLUMN IF NOT EXISTS swift_code character varying(30);
ALTER TABLE public.banks ADD COLUMN IF NOT EXISTS head_office_address character varying(500);
ALTER TABLE public.banks ADD COLUMN IF NOT EXISTS contact_details character varying(255);
ALTER TABLE public.banks ADD COLUMN IF NOT EXISTS branch character varying(255);
ALTER TABLE public.banks ADD COLUMN IF NOT EXISTS account_number character varying(100);

ALTER TABLE public.payment_method ADD COLUMN IF NOT EXISTS country_code character varying(2);
ALTER TABLE public.payment_method ADD COLUMN IF NOT EXISTS bank_id bigint;

-- Holidays are defined per country: names and dates may repeat across countries.
ALTER TABLE public.holiday_definitions DROP CONSTRAINT IF EXISTS uk_bva8jxklxydem2y6qtrwbeh3e;
ALTER TABLE public.holiday_definitions ADD COLUMN IF NOT EXISTS holiday_type character varying(40) DEFAULT 'PUBLIC';
ALTER TABLE public.holiday_definitions ADD COLUMN IF NOT EXISTS paid boolean DEFAULT true;
ALTER TABLE public.holiday_definitions ADD COLUMN IF NOT EXISTS applies_to character varying(100) DEFAULT 'ALL';
CREATE UNIQUE INDEX IF NOT EXISTS uk_holiday_def_country_name
    ON public.holiday_definitions (country_code, lower(name)) WHERE deleted = false;

ALTER TABLE public.holidays DROP CONSTRAINT IF EXISTS uk7nkeamugh5vbaf3wisaf6802j;
ALTER TABLE public.holidays ADD COLUMN IF NOT EXISTS country_code character varying(2) DEFAULT 'ZW';
ALTER TABLE public.holidays ADD COLUMN IF NOT EXISTS source character varying(30) DEFAULT 'GENERATED';
CREATE UNIQUE INDEX IF NOT EXISTS uk_holidays_date_country
    ON public.holidays (date, country_code) WHERE deleted = false;

CREATE TABLE IF NOT EXISTS public.holiday_generation_history (
    id BIGSERIAL PRIMARY KEY,
    created_by character varying(255),
    last_modified_by character varying(255),
    created_date timestamp without time zone,
    last_modified_date timestamp without time zone,
    version integer DEFAULT 0,
    deleted boolean DEFAULT false,
    active boolean DEFAULT true,
    country_code character varying(2) NOT NULL,
    holiday_year integer NOT NULL,
    definitions_count integer DEFAULT 0,
    generated_count integer DEFAULT 0,
    skipped_count integer DEFAULT 0,
    run_type character varying(30) DEFAULT 'MANUAL',
    run_by character varying(255),
    generated_at timestamp without time zone DEFAULT now(),
    notes character varying(500)
);

-- Institute / Edupack account licensing
CREATE TABLE IF NOT EXISTS public.institute_license (
    id BIGSERIAL PRIMARY KEY,
    created_by character varying(255),
    last_modified_by character varying(255),
    created_date timestamp without time zone,
    last_modified_date timestamp without time zone,
    version integer DEFAULT 0,
    deleted boolean DEFAULT false,
    active boolean DEFAULT true,
    institute_id bigint NOT NULL,
    institute_code character varying(64),
    institute_name character varying(255),
    country_code character varying(2),
    license_key character varying(255) NOT NULL,
    license_type character varying(32) NOT NULL DEFAULT 'STANDARD',
    issued_to character varying(255),
    issued_date date,
    expires_date date,
    grace_days integer DEFAULT 14,
    max_users integer,
    max_campuses integer,
    status character varying(32) DEFAULT 'ACTIVE',
    last_verified_at timestamp without time zone,
    last_verification_source character varying(50),
    last_verification_message character varying(500),
    verification_endpoint character varying(500),
    offline_grace_hours integer DEFAULT 72,
    notes character varying(1000)
);

CREATE TABLE IF NOT EXISTS public.institute_license_verification (
    id BIGSERIAL PRIMARY KEY,
    created_by character varying(255),
    last_modified_by character varying(255),
    created_date timestamp without time zone,
    last_modified_date timestamp without time zone,
    version integer DEFAULT 0,
    deleted boolean DEFAULT false,
    active boolean DEFAULT true,
    license_id bigint NOT NULL,
    institute_id bigint,
    verified_at timestamp without time zone DEFAULT now(),
    verification_source character varying(50),
    previous_status character varying(32),
    new_status character varying(32),
    message character varying(500),
    remote_reference character varying(255)
);
