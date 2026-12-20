-- ============================================================================
-- V73: Central Edupack license issuance registry & online verification
-- ============================================================================
CREATE TABLE IF NOT EXISTS public.license_issuance (
    id BIGSERIAL PRIMARY KEY,
    created_by character varying(255),
    last_modified_by character varying(255),
    created_date timestamp without time zone,
    last_modified_date timestamp without time zone,
    version integer DEFAULT 0,
    deleted boolean DEFAULT false,
    active boolean DEFAULT true,
    license_key character varying(255) NOT NULL UNIQUE,
    license_type character varying(32) NOT NULL DEFAULT 'STANDARD',
    issued_to character varying(255),
    institute_code character varying(64),
    country_code character varying(2),
    issued_date date,
    expires_date date,
    grace_days integer DEFAULT 14,
    max_users integer,
    max_campuses integer,
    status character varying(32) DEFAULT 'ACTIVE',
    signature character varying(255),
    notes character varying(1000)
);
