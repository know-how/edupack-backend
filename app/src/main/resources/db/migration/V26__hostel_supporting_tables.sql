-- ============================================================================
-- Edupack ERP - V26: Hostel amenity, comment and maintenance tables
-- ============================================================================
-- Completes the HostelManagement entity surface so Hibernate validation and
-- the module's amenity/comment/maintenance controllers can start.
-- ============================================================================

CREATE TABLE IF NOT EXISTS public.hostel_amenity (
    id                   BIGSERIAL PRIMARY KEY,
    active               boolean DEFAULT true,
    created_by           character varying(255),
    created_date         timestamp(6) without time zone,
    deleted              boolean DEFAULT false,
    last_modified_by     character varying(255),
    last_modified_date   timestamp(6) without time zone,
    version              integer,
    name                 character varying(255),
    description          character varying(255),
    availability         character varying(255),
    cost                 double precision,
    rules_and_regulations character varying(255),
    accessibility        boolean,
    additional_services  character varying(255)
);

CREATE TABLE IF NOT EXISTS public.hostel_comment (
    id                   BIGSERIAL PRIMARY KEY,
    active               boolean DEFAULT true,
    created_by           character varying(255),
    created_date         timestamp(6) without time zone,
    deleted              boolean DEFAULT false,
    last_modified_by     character varying(255),
    last_modified_date   timestamp(6) without time zone,
    version              integer,
    message              character varying(255),
    student_id           bigint,
    hostel_id            bigint
);

CREATE TABLE IF NOT EXISTS public.hostel_maintenance (
    id                   BIGSERIAL PRIMARY KEY,
    active               boolean DEFAULT true,
    created_by           character varying(255),
    created_date         timestamp(6) without time zone,
    deleted              boolean DEFAULT false,
    last_modified_by     character varying(255),
    last_modified_date   timestamp(6) without time zone,
    version              integer,
    description          character varying(255),
    status               character varying(255),
    assigned_to          character varying(255),
    hostel_id            bigint
);

CREATE INDEX IF NOT EXISTS idx_hostel_comment_student ON public.hostel_comment (student_id);
CREATE INDEX IF NOT EXISTS idx_hostel_comment_hostel ON public.hostel_comment (hostel_id);
CREATE INDEX IF NOT EXISTS idx_hostel_maintenance_hostel ON public.hostel_maintenance (hostel_id);

DO $$
BEGIN
    IF NOT EXISTS (SELECT 1 FROM pg_constraint WHERE conname = 'fk_hostel_comment_student') THEN
        ALTER TABLE public.hostel_comment
            ADD CONSTRAINT fk_hostel_comment_student
            FOREIGN KEY (student_id) REFERENCES public.admission_student (id);
    END IF;
    IF NOT EXISTS (SELECT 1 FROM pg_constraint WHERE conname = 'fk_hostel_comment_hostel') THEN
        ALTER TABLE public.hostel_comment
            ADD CONSTRAINT fk_hostel_comment_hostel
            FOREIGN KEY (hostel_id) REFERENCES public.hostel_detail (id);
    END IF;
    IF NOT EXISTS (SELECT 1 FROM pg_constraint WHERE conname = 'fk_hostel_maintenance_hostel') THEN
        ALTER TABLE public.hostel_maintenance
            ADD CONSTRAINT fk_hostel_maintenance_hostel
            FOREIGN KEY (hostel_id) REFERENCES public.hostel_detail (id);
    END IF;
END $$;
