-- ============================================================================
-- Edupack ERP - V43: File movement (physical registry)
-- ============================================================================
-- Register physical files, their contents/pages, borrowing requests, issue and
-- return, and inter-employee transfers with history.

CREATE TABLE IF NOT EXISTS public.file_detail (
    id                  BIGSERIAL PRIMARY KEY,
    active              boolean DEFAULT true,
    created_by          character varying(255),
    created_date        timestamp(6) without time zone,
    deleted             boolean DEFAULT false,
    last_modified_by    character varying(255),
    last_modified_date  timestamp(6) without time zone,
    version             integer,
    file_name           character varying(255) NOT NULL,
    file_type           character varying(80),
    serial_no           character varying(120) NOT NULL,
    description         character varying(1000),
    status              character varying(32) NOT NULL DEFAULT 'AVAILABLE',
    issued_to           bigint
);

CREATE UNIQUE INDEX IF NOT EXISTS ux_file_detail_serial
    ON public.file_detail (serial_no);

CREATE INDEX IF NOT EXISTS ix_file_detail_status
    ON public.file_detail (status);

CREATE TABLE IF NOT EXISTS public.file_content (
    id                  BIGSERIAL PRIMARY KEY,
    active              boolean DEFAULT true,
    created_by          character varying(255),
    created_date        timestamp(6) without time zone,
    deleted             boolean DEFAULT false,
    last_modified_by    character varying(255),
    last_modified_date  timestamp(6) without time zone,
    version             integer,
    file_detail_id      bigint NOT NULL,
    content             text NOT NULL,
    pages               double precision NOT NULL DEFAULT 0,
    CONSTRAINT fk_file_content_detail
        FOREIGN KEY (file_detail_id) REFERENCES public.file_detail (id) ON DELETE CASCADE
);

CREATE INDEX IF NOT EXISTS ix_file_content_detail
    ON public.file_content (file_detail_id);

CREATE TABLE IF NOT EXISTS public.file_request (
    id                  BIGSERIAL PRIMARY KEY,
    active              boolean DEFAULT true,
    created_by          character varying(255),
    created_date        timestamp(6) without time zone,
    deleted             boolean DEFAULT false,
    last_modified_by    character varying(255),
    last_modified_date  timestamp(6) without time zone,
    version             integer,
    user_id             bigint NOT NULL,
    file_detail_id      bigint,
    file_name           character varying(255) NOT NULL,
    file_type           character varying(80),
    serial_no           character varying(120),
    description         character varying(1000),
    status              character varying(32) NOT NULL DEFAULT 'PENDING',
    CONSTRAINT fk_file_request_detail
        FOREIGN KEY (file_detail_id) REFERENCES public.file_detail (id) ON DELETE SET NULL
);

CREATE INDEX IF NOT EXISTS ix_file_request_user
    ON public.file_request (user_id);

CREATE INDEX IF NOT EXISTS ix_file_request_status
    ON public.file_request (status);

CREATE TABLE IF NOT EXISTS public.file_history (
    id                  BIGSERIAL PRIMARY KEY,
    active              boolean DEFAULT true,
    created_by          character varying(255),
    created_date        timestamp(6) without time zone,
    deleted             boolean DEFAULT false,
    last_modified_by    character varying(255),
    last_modified_date  timestamp(6) without time zone,
    version             integer,
    file_detail_id      bigint NOT NULL,
    request_id          bigint,
    borrowed_by         bigint,
    date_borrowed       date,
    issued_by           character varying(255),
    type                character varying(64) NOT NULL,
    CONSTRAINT fk_file_history_detail
        FOREIGN KEY (file_detail_id) REFERENCES public.file_detail (id) ON DELETE CASCADE,
    CONSTRAINT fk_file_history_request
        FOREIGN KEY (request_id) REFERENCES public.file_request (id) ON DELETE SET NULL
);

CREATE INDEX IF NOT EXISTS ix_file_history_detail
    ON public.file_history (file_detail_id);

CREATE TABLE IF NOT EXISTS public.file_transfer (
    id                  BIGSERIAL PRIMARY KEY,
    active              boolean DEFAULT true,
    created_by          character varying(255),
    created_date        timestamp(6) without time zone,
    deleted             boolean DEFAULT false,
    last_modified_by    character varying(255),
    last_modified_date  timestamp(6) without time zone,
    version             integer,
    file_detail_id      bigint NOT NULL,
    from_user           bigint NOT NULL,
    to_user             bigint NOT NULL,
    transfer_date       date NOT NULL,
    notes               character varying(1000),
    status              character varying(32) NOT NULL DEFAULT 'PENDING',
    CONSTRAINT fk_file_transfer_detail
        FOREIGN KEY (file_detail_id) REFERENCES public.file_detail (id) ON DELETE CASCADE
);

CREATE INDEX IF NOT EXISTS ix_file_transfer_to
    ON public.file_transfer (to_user);

CREATE INDEX IF NOT EXISTS ix_file_transfer_status
    ON public.file_transfer (status);
