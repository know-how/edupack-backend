-- V7: Extend the campus table with the full parameter-set columns the
-- Campus UI form sends (state, zip, timezone, geo, tax, branding, contact).
-- Required so Hibernate ddl-auto=validate matches the Campus entity.

ALTER TABLE campus ADD COLUMN IF NOT EXISTS state varchar(255);
ALTER TABLE campus ADD COLUMN IF NOT EXISTS zip_code varchar(255);
ALTER TABLE campus ADD COLUMN IF NOT EXISTS timezone varchar(255);
ALTER TABLE campus ADD COLUMN IF NOT EXISTS latitude double precision;
ALTER TABLE campus ADD COLUMN IF NOT EXISTS longitude double precision;
ALTER TABLE campus ADD COLUMN IF NOT EXISTS tax_registration_number varchar(255);
ALTER TABLE campus ADD COLUMN IF NOT EXISTS logo_url varchar(255);
ALTER TABLE campus ADD COLUMN IF NOT EXISTS contact_person varchar(255);
