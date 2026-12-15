-- ============================================================================
-- Edupack ERP - V44: Property management
-- ============================================================================
-- Municipal property register: property details, dependants, ownership changes,
-- service disconnections/reconnections, documents and configurable service types.

CREATE TABLE IF NOT EXISTS public.property_detail (
    id                     BIGSERIAL PRIMARY KEY,
    active                 boolean DEFAULT true,
    created_by             character varying(255),
    created_date           timestamp(6) without time zone,
    deleted                boolean DEFAULT false,
    last_modified_by       character varying(255),
    last_modified_date     timestamp(6) without time zone,
    version                integer,
    account_number         character varying(64) NOT NULL,
    house_number           character varying(64),
    stand_number           character varying(64),
    stand_size             double precision,
    establishment_year     integer,
    property_value         numeric(19,2),
    ownership_type         character varying(64),
    latitude               double precision,
    longitude              double precision,
    water_connection       boolean,
    sewer_connection       boolean,
    meter_number           bigint,
    meter_status           character varying(64),
    file_number            character varying(64),
    file_barcode           character varying(64)
);

CREATE UNIQUE INDEX IF NOT EXISTS ux_property_detail_account
    ON public.property_detail (account_number);

CREATE UNIQUE INDEX IF NOT EXISTS ux_property_detail_file
    ON public.property_detail (file_number);

CREATE UNIQUE INDEX IF NOT EXISTS ux_property_detail_barcode
    ON public.property_detail (file_barcode);

CREATE INDEX IF NOT EXISTS ix_property_detail_ownership
    ON public.property_detail (ownership_type);

CREATE TABLE IF NOT EXISTS public.property_dependant (
    id                  BIGSERIAL PRIMARY KEY,
    active              boolean DEFAULT true,
    created_by          character varying(255),
    created_date        timestamp(6) without time zone,
    deleted             boolean DEFAULT false,
    last_modified_by    character varying(255),
    last_modified_date  timestamp(6) without time zone,
    version             integer,
    property_id         bigint NOT NULL,
    full_name           character varying(255),
    gender              character varying(32),
    national_id         character varying(64),
    relationship        character varying(64),
    CONSTRAINT fk_property_dependant_property
        FOREIGN KEY (property_id) REFERENCES public.property_detail (id) ON DELETE CASCADE
);

CREATE INDEX IF NOT EXISTS ix_property_dependant_property
    ON public.property_dependant (property_id);

CREATE TABLE IF NOT EXISTS public.property_ownership (
    id                       BIGSERIAL PRIMARY KEY,
    active                   boolean DEFAULT true,
    created_by               character varying(255),
    created_date             timestamp(6) without time zone,
    deleted                  boolean DEFAULT false,
    last_modified_by         character varying(255),
    last_modified_date       timestamp(6) without time zone,
    version                  integer,
    property_id              bigint NOT NULL,
    cession_number           integer NOT NULL,
    cession_date             date,
    nature_of_change         character varying(255),
    new_owner                character varying(255),
    previous_owner_name      character varying(255),
    previous_owner_id        character varying(64),
    previous_owner_contact   character varying(64),
    year_of_purchase         date,
    year_sold                date,
    posted_by                character varying(120),
    CONSTRAINT fk_property_ownership_property
        FOREIGN KEY (property_id) REFERENCES public.property_detail (id) ON DELETE CASCADE
);

CREATE UNIQUE INDEX IF NOT EXISTS ux_property_ownership_cession
    ON public.property_ownership (cession_number);

CREATE INDEX IF NOT EXISTS ix_property_ownership_property
    ON public.property_ownership (property_id);

CREATE TABLE IF NOT EXISTS public.property_disconnection (
    id                      BIGSERIAL PRIMARY KEY,
    active                  boolean DEFAULT true,
    created_by              character varying(255),
    created_date            timestamp(6) without time zone,
    deleted                 boolean DEFAULT false,
    last_modified_by        character varying(255),
    last_modified_date      timestamp(6) without time zone,
    version                 integer,
    property_id             bigint NOT NULL,
    disconnection_date      date,
    reason                  character varying(500),
    service_type            character varying(64),
    reconnection_condition  character varying(500),
    authorised_by           character varying(120),
    status                  character varying(32) DEFAULT 'ACTIVE',
    entered_by              character varying(120),
    CONSTRAINT fk_property_disconnection_property
        FOREIGN KEY (property_id) REFERENCES public.property_detail (id) ON DELETE CASCADE
);

CREATE INDEX IF NOT EXISTS ix_property_disconnection_property
    ON public.property_disconnection (property_id);

CREATE INDEX IF NOT EXISTS ix_property_disconnection_status
    ON public.property_disconnection (status);

CREATE TABLE IF NOT EXISTS public.property_connection (
    id                    BIGSERIAL PRIMARY KEY,
    active                boolean DEFAULT true,
    created_by            character varying(255),
    created_date          timestamp(6) without time zone,
    deleted               boolean DEFAULT false,
    last_modified_by      character varying(255),
    last_modified_date    timestamp(6) without time zone,
    version               integer,
    disconnection_id      bigint NOT NULL,
    reconnection_date     date,
    notes                 character varying(500),
    authorised_by         character varying(120),
    authorisation_proof   character varying(1000),
    entered_by            character varying(120),
    CONSTRAINT fk_property_connection_disconnection
        FOREIGN KEY (disconnection_id) REFERENCES public.property_disconnection (id) ON DELETE CASCADE
);

CREATE INDEX IF NOT EXISTS ix_property_connection_disconnection
    ON public.property_connection (disconnection_id);

CREATE TABLE IF NOT EXISTS public.property_document (
    id                  BIGSERIAL PRIMARY KEY,
    active              boolean DEFAULT true,
    created_by          character varying(255),
    created_date        timestamp(6) without time zone,
    deleted             boolean DEFAULT false,
    last_modified_by    character varying(255),
    last_modified_date  timestamp(6) without time zone,
    version             integer,
    property_id         bigint NOT NULL,
    name                character varying(255),
    description         character varying(1000),
    path                character varying(1000),
    CONSTRAINT fk_property_document_property
        FOREIGN KEY (property_id) REFERENCES public.property_detail (id) ON DELETE CASCADE
);

CREATE INDEX IF NOT EXISTS ix_property_document_property
    ON public.property_document (property_id);

CREATE TABLE IF NOT EXISTS public.property_service_type (
    id                  BIGSERIAL PRIMARY KEY,
    active              boolean DEFAULT true,
    created_by          character varying(255),
    created_date        timestamp(6) without time zone,
    deleted             boolean DEFAULT false,
    last_modified_by    character varying(255),
    last_modified_date  timestamp(6) without time zone,
    version             integer,
    name                character varying(255) NOT NULL
);

CREATE UNIQUE INDEX IF NOT EXISTS ux_property_service_type_name
    ON public.property_service_type (name);
