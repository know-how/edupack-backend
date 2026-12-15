-- Accreditations and institute values
CREATE TABLE public.accreditation (
    id bigint NOT NULL,
    active boolean DEFAULT true,
    created_by character varying(255),
    created_date timestamp(6) without time zone,
    deleted boolean DEFAULT false,
    last_modified_by character varying(255),
    last_modified_date timestamp(6) without time zone,
    version integer,
    name character varying(255) NOT NULL,
    issuing_body character varying(255) NOT NULL,
    date_issued date,
    expiry_date date,
    renewal_date date,
    review_date date,
    attachment_url character varying(500),
    attachment_name character varying(255),
    attachment_stored_name character varying(255),
    institute_id bigint
);

CREATE SEQUENCE public.accreditation_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;

ALTER SEQUENCE public.accreditation_id_seq OWNED BY public.accreditation.id;
ALTER TABLE ONLY public.accreditation ALTER COLUMN id SET DEFAULT nextval('public.accreditation_id_seq'::regclass);
ALTER TABLE ONLY public.accreditation ADD CONSTRAINT accreditation_pkey PRIMARY KEY (id);

CREATE INDEX idx_accreditation_expiry_date ON public.accreditation (expiry_date);
CREATE INDEX idx_accreditation_renewal_date ON public.accreditation (renewal_date);
CREATE INDEX idx_accreditation_review_date ON public.accreditation (review_date);
CREATE INDEX idx_accreditation_institute_id ON public.accreditation (institute_id);

CREATE TABLE public.institute_value (
    id bigint NOT NULL,
    active boolean DEFAULT true,
    created_by character varying(255),
    created_date timestamp(6) without time zone,
    deleted boolean DEFAULT false,
    last_modified_by character varying(255),
    last_modified_date timestamp(6) without time zone,
    version integer,
    title character varying(255) NOT NULL,
    description character varying(2000) NOT NULL,
    institute_id bigint
);

CREATE SEQUENCE public.institute_value_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;

ALTER SEQUENCE public.institute_value_id_seq OWNED BY public.institute_value.id;
ALTER TABLE ONLY public.institute_value ALTER COLUMN id SET DEFAULT nextval('public.institute_value_id_seq'::regclass);
ALTER TABLE ONLY public.institute_value ADD CONSTRAINT institute_value_pkey PRIMARY KEY (id);

CREATE INDEX idx_institute_value_institute_id ON public.institute_value (institute_id);
