-- ============================================================================
-- Edupack ERP - V45: Fleet operations
-- ============================================================================
-- Driver register, vehicle expenses, current licences and fleet manager contacts.

CREATE TABLE IF NOT EXISTS public.vehicle_driver (
    id                  BIGSERIAL PRIMARY KEY,
    active              boolean DEFAULT true,
    created_by          character varying(255),
    created_date        timestamp(6) without time zone,
    deleted             boolean DEFAULT false,
    last_modified_by    character varying(255),
    last_modified_date  timestamp(6) without time zone,
    version             integer,
    name                character varying(120) NOT NULL,
    license_class       character varying(50),
    license_number      character varying(60),
    license_copy_url    character varying(1000)
);

CREATE INDEX IF NOT EXISTS ix_vehicle_driver_name
    ON public.vehicle_driver (name);

CREATE TABLE IF NOT EXISTS public.vehicle_expense (
    id                    BIGSERIAL PRIMARY KEY,
    active                boolean DEFAULT true,
    created_by            character varying(255),
    created_date          timestamp(6) without time zone,
    deleted               boolean DEFAULT false,
    last_modified_by      character varying(255),
    last_modified_date    timestamp(6) without time zone,
    version               integer,
    expense_date          date NOT NULL,
    vehicle_id            bigint NOT NULL,
    last_closing_mileage  double precision,
    expense_type          character varying(50),
    description           character varying(500),
    expense_cost          numeric(19,4),
    notes                 character varying(500),
    CONSTRAINT fk_vehicle_expense_vehicle
        FOREIGN KEY (vehicle_id) REFERENCES public.vehicle (id) ON DELETE CASCADE
);

CREATE INDEX IF NOT EXISTS ix_vehicle_expense_vehicle
    ON public.vehicle_expense (vehicle_id);

CREATE INDEX IF NOT EXISTS ix_vehicle_expense_date
    ON public.vehicle_expense (expense_date);

CREATE TABLE IF NOT EXISTS public.current_vehicle_license (
    id                  BIGSERIAL PRIMARY KEY,
    active              boolean DEFAULT true,
    created_by          character varying(255),
    created_date        timestamp(6) without time zone,
    deleted             boolean DEFAULT false,
    last_modified_by    character varying(255),
    last_modified_date  timestamp(6) without time zone,
    version             integer,
    vehicle_id          bigint NOT NULL,
    license_type        character varying(50),
    valid_from          date,
    valid_until         date,
    CONSTRAINT fk_current_license_vehicle
        FOREIGN KEY (vehicle_id) REFERENCES public.vehicle (id) ON DELETE CASCADE
);

CREATE INDEX IF NOT EXISTS ix_current_license_vehicle
    ON public.current_vehicle_license (vehicle_id);

CREATE INDEX IF NOT EXISTS ix_current_license_valid_until
    ON public.current_vehicle_license (valid_until);

CREATE TABLE IF NOT EXISTS public.vehicle_manager_detail (
    id                  BIGSERIAL PRIMARY KEY,
    active              boolean DEFAULT true,
    created_by          character varying(255),
    created_date        timestamp(6) without time zone,
    deleted             boolean DEFAULT false,
    last_modified_by    character varying(255),
    last_modified_date  timestamp(6) without time zone,
    version             integer,
    name                character varying(120) NOT NULL,
    email               character varying(150),
    phone_number        character varying(30)
);
