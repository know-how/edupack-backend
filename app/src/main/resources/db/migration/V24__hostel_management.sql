-- ============================================================================
-- Edupack ERP - V24: Hostel Management
-- ============================================================================
-- Hostel buildings, room categories, rooms, student requests, allocation
-- (check-in) history and the student portal application workflow.
-- Idempotent so it is safe on databases where the old module never ran.
-- ============================================================================

CREATE TABLE IF NOT EXISTS public.hostel_detail (
    id                  BIGSERIAL PRIMARY KEY,
    active              boolean DEFAULT true,
    created_by          character varying(255),
    created_date        timestamp(6) without time zone,
    deleted             boolean DEFAULT false,
    last_modified_by    character varying(255),
    last_modified_date  timestamp(6) without time zone,
    version             integer,
    name                character varying(255) NOT NULL,
    address             character varying(255) NOT NULL,
    total_rooms         integer,
    warden_name         character varying(255)
);

ALTER TABLE public.hostel_detail ADD COLUMN IF NOT EXISTS warden_name character varying(255);

CREATE TABLE IF NOT EXISTS public.hostel_room_category (
    id                  BIGSERIAL PRIMARY KEY,
    active              boolean DEFAULT true,
    created_by          character varying(255),
    created_date        timestamp(6) without time zone,
    deleted             boolean DEFAULT false,
    last_modified_by    character varying(255),
    last_modified_date  timestamp(6) without time zone,
    version             integer,
    category            character varying(255) NOT NULL,
    description         character varying(255)
);

CREATE TABLE IF NOT EXISTS public.hostel_room (
    id                  BIGSERIAL PRIMARY KEY,
    active              boolean DEFAULT true,
    created_by          character varying(255),
    created_date        timestamp(6) without time zone,
    deleted             boolean DEFAULT false,
    last_modified_by    character varying(255),
    last_modified_date  timestamp(6) without time zone,
    version             integer,
    room_number         character varying(255) NOT NULL,
    capacity            integer,
    availability        boolean DEFAULT true,
    price               double precision,
    hostel_id           bigint,
    condition           character varying(32),
    category_id         bigint
);

CREATE TABLE IF NOT EXISTS public.hostel_request (
    id                          BIGSERIAL PRIMARY KEY,
    active                      boolean DEFAULT true,
    created_by                  character varying(255),
    created_date                timestamp(6) without time zone,
    deleted                     boolean DEFAULT false,
    last_modified_by            character varying(255),
    last_modified_date          timestamp(6) without time zone,
    version                     integer,
    request_type                character varying(255) NOT NULL,
    description                 character varying(255) NOT NULL,
    is_completed                boolean DEFAULT false,
    status                      character varying(32) DEFAULT 'PENDING',
    student_id                  bigint,
    hostel_id                   bigint,
    preferred_category_id       bigint,
    allocated_room_id           bigint,
    admin_notes                 character varying(1000),
    preferred_check_in_date     date,
    preferred_check_out_date    date
);

ALTER TABLE public.hostel_request
    ADD COLUMN IF NOT EXISTS status character varying(32) DEFAULT 'PENDING';
ALTER TABLE public.hostel_request
    ADD COLUMN IF NOT EXISTS preferred_category_id bigint;
ALTER TABLE public.hostel_request
    ADD COLUMN IF NOT EXISTS allocated_room_id bigint;
ALTER TABLE public.hostel_request
    ADD COLUMN IF NOT EXISTS admin_notes character varying(1000);
ALTER TABLE public.hostel_request
    ADD COLUMN IF NOT EXISTS preferred_check_in_date date;
ALTER TABLE public.hostel_request
    ADD COLUMN IF NOT EXISTS preferred_check_out_date date;

CREATE TABLE IF NOT EXISTS public.hostel_history (
    id                  BIGSERIAL PRIMARY KEY,
    active              boolean DEFAULT true,
    created_by          character varying(255),
    created_date        timestamp(6) without time zone,
    deleted             boolean DEFAULT false,
    last_modified_by    character varying(255),
    last_modified_date  timestamp(6) without time zone,
    version             integer,
    check_in_date       date NOT NULL,
    check_out_date      date NOT NULL,
    room_id             bigint,
    student_id          bigint
);

CREATE UNIQUE INDEX IF NOT EXISTS uk_hostel_room_number
    ON public.hostel_room (room_number);
CREATE INDEX IF NOT EXISTS idx_hostel_room_hostel ON public.hostel_room (hostel_id);
CREATE INDEX IF NOT EXISTS idx_hostel_room_category ON public.hostel_room (category_id);
CREATE INDEX IF NOT EXISTS idx_hostel_request_student ON public.hostel_request (student_id);
CREATE INDEX IF NOT EXISTS idx_hostel_request_hostel ON public.hostel_request (hostel_id);
CREATE INDEX IF NOT EXISTS idx_hostel_request_status ON public.hostel_request (status);
CREATE INDEX IF NOT EXISTS idx_hostel_history_student ON public.hostel_history (student_id);
CREATE INDEX IF NOT EXISTS idx_hostel_history_room ON public.hostel_history (room_id);

DO $$
BEGIN
    IF NOT EXISTS (SELECT 1 FROM pg_constraint WHERE conname = 'fk_hostel_room_hostel') THEN
        ALTER TABLE public.hostel_room
            ADD CONSTRAINT fk_hostel_room_hostel
            FOREIGN KEY (hostel_id) REFERENCES public.hostel_detail (id);
    END IF;
    IF NOT EXISTS (SELECT 1 FROM pg_constraint WHERE conname = 'fk_hostel_room_category') THEN
        ALTER TABLE public.hostel_room
            ADD CONSTRAINT fk_hostel_room_category
            FOREIGN KEY (category_id) REFERENCES public.hostel_room_category (id);
    END IF;
    IF NOT EXISTS (SELECT 1 FROM pg_constraint WHERE conname = 'fk_hostel_request_student') THEN
        ALTER TABLE public.hostel_request
            ADD CONSTRAINT fk_hostel_request_student
            FOREIGN KEY (student_id) REFERENCES public.admission_student (id);
    END IF;
    IF NOT EXISTS (SELECT 1 FROM pg_constraint WHERE conname = 'fk_hostel_request_hostel') THEN
        ALTER TABLE public.hostel_request
            ADD CONSTRAINT fk_hostel_request_hostel
            FOREIGN KEY (hostel_id) REFERENCES public.hostel_detail (id);
    END IF;
    IF NOT EXISTS (SELECT 1 FROM pg_constraint WHERE conname = 'fk_hostel_request_preferred_category') THEN
        ALTER TABLE public.hostel_request
            ADD CONSTRAINT fk_hostel_request_preferred_category
            FOREIGN KEY (preferred_category_id) REFERENCES public.hostel_room_category (id);
    END IF;
    IF NOT EXISTS (SELECT 1 FROM pg_constraint WHERE conname = 'fk_hostel_request_allocated_room') THEN
        ALTER TABLE public.hostel_request
            ADD CONSTRAINT fk_hostel_request_allocated_room
            FOREIGN KEY (allocated_room_id) REFERENCES public.hostel_room (id);
    END IF;
    IF NOT EXISTS (SELECT 1 FROM pg_constraint WHERE conname = 'fk_hostel_history_room') THEN
        ALTER TABLE public.hostel_history
            ADD CONSTRAINT fk_hostel_history_room
            FOREIGN KEY (room_id) REFERENCES public.hostel_room (id);
    END IF;
    IF NOT EXISTS (SELECT 1 FROM pg_constraint WHERE conname = 'fk_hostel_history_student') THEN
        ALTER TABLE public.hostel_history
            ADD CONSTRAINT fk_hostel_history_student
            FOREIGN KEY (student_id) REFERENCES public.admission_student (id);
    END IF;
END $$;

-- Starter categories so the first room/hostel forms are usable immediately.
INSERT INTO public.hostel_room_category (category, description, active, deleted)
SELECT 'Single', 'Single-occupancy room', true, false
WHERE NOT EXISTS (SELECT 1 FROM public.hostel_room_category WHERE lower(category) = 'single');

INSERT INTO public.hostel_room_category (category, description, active, deleted)
SELECT 'Double', 'Two-occupancy room', true, false
WHERE NOT EXISTS (SELECT 1 FROM public.hostel_room_category WHERE lower(category) = 'double');

INSERT INTO public.hostel_room_category (category, description, active, deleted)
SELECT 'Shared', 'Shared dormitory-style room', true, false
WHERE NOT EXISTS (SELECT 1 FROM public.hostel_room_category WHERE lower(category) = 'shared');
