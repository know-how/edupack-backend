-- ============================================================================
-- V68: Event Management module
-- ============================================================================
CREATE TABLE IF NOT EXISTS public.event_management_event (
    id BIGSERIAL PRIMARY KEY,
    created_by character varying(255),
    last_modified_by character varying(255),
    created_date timestamp without time zone,
    last_modified_date timestamp without time zone,
    version integer DEFAULT 0,
    deleted boolean DEFAULT false,
    active boolean DEFAULT true,
    title character varying(255) NOT NULL,
    description text,
    event_type character varying(40) DEFAULT 'MEETING',
    category character varying(80),
    start_date_time timestamp without time zone NOT NULL,
    end_date_time timestamp without time zone,
    all_day boolean DEFAULT false,
    venue character varying(255),
    organizer character varying(255),
    organizer_email character varying(255),
    department character varying(255),
    campus_name character varying(255),
    visibility character varying(30) DEFAULT 'PUBLIC',
    status character varying(30) DEFAULT 'PLANNED',
    capacity integer,
    registered_count integer DEFAULT 0,
    requires_registration boolean DEFAULT false,
    registration_deadline date,
    color character varying(30) DEFAULT '#2563eb',
    notes text
);

CREATE TABLE IF NOT EXISTS public.event_management_registration (
    id BIGSERIAL PRIMARY KEY,
    created_by character varying(255),
    last_modified_by character varying(255),
    created_date timestamp without time zone,
    last_modified_date timestamp without time zone,
    version integer DEFAULT 0,
    deleted boolean DEFAULT false,
    active boolean DEFAULT true,
    event_id bigint NOT NULL REFERENCES public.event_management_event(id) ON DELETE CASCADE,
    attendee_name character varying(255) NOT NULL,
    email character varying(255),
    phone character varying(80),
    organization character varying(255),
    status character varying(30) DEFAULT 'REGISTERED',
    registration_date timestamp without time zone,
    attended_at timestamp without time zone,
    notes text
);

CREATE INDEX IF NOT EXISTS idx_event_mgmt_event_start ON public.event_management_event(start_date_time);
CREATE INDEX IF NOT EXISTS idx_event_mgmt_event_status ON public.event_management_event(status);
CREATE INDEX IF NOT EXISTS idx_event_mgmt_registration_event ON public.event_management_registration(event_id);
