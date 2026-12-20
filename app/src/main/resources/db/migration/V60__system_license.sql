-- ============================================================================
-- Edupack ERP - V60: Offline license and renewal tracking
-- ============================================================================

CREATE TABLE IF NOT EXISTS public.system_license (
    id                  BIGSERIAL PRIMARY KEY,
    active              boolean DEFAULT true,
    created_by          character varying(255),
    created_date        timestamp(6) without time zone,
    deleted             boolean DEFAULT false,
    last_modified_by    character varying(255),
    last_modified_date  timestamp(6) without time zone,
    version             integer,
    license_ref         character varying(64) NOT NULL,
    license_key         character varying(255),
    license_type        character varying(32) NOT NULL DEFAULT 'TRIAL',
    issued_to           character varying(255),
    issued_date         date,
    expires_date        date,
    grace_days          integer NOT NULL DEFAULT 14,
    max_users           integer,
    status              character varying(32) NOT NULL DEFAULT 'ACTIVE',
    notes               character varying(1000),
    last_checked_date   timestamp(6) without time zone,
    CONSTRAINT uk_system_license_ref UNIQUE (license_ref)
);

INSERT INTO public.system_license
    (active, deleted, version, license_ref, license_key, license_type, issued_to,
     issued_date, expires_date, grace_days, status, notes, last_checked_date,
     created_date, last_modified_date)
SELECT true, false, 0, 'DEFAULT',
       'TRIAL-' || to_char(CURRENT_DATE, 'YYYYMMDD'),
       'TRIAL', 'Edupack Desktop', CURRENT_DATE, CURRENT_DATE + 30, 14, 'ACTIVE',
       'Initial 30-day desktop trial. Activate a license key before expiry.',
       now(), now(), now()
WHERE NOT EXISTS (SELECT 1 FROM public.system_license WHERE license_ref = 'DEFAULT');
