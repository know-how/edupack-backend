-- Legal entities registered under the institution
CREATE TABLE public.legal_entity (
    id bigint NOT NULL,
    active boolean DEFAULT true,
    created_by character varying(255),
    created_date timestamp(6) without time zone,
    deleted boolean DEFAULT false,
    last_modified_by character varying(255),
    last_modified_date timestamp(6) without time zone,
    version integer,
    name character varying(255) NOT NULL,
    registration_number character varying(255) NOT NULL,
    tax_id character varying(255),
    date_registered date,
    expiration_date date,
    document_url character varying(500),
    document_name character varying(255),
    document_stored_name character varying(255),
    institute_id bigint
);

CREATE SEQUENCE public.legal_entity_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;

ALTER SEQUENCE public.legal_entity_id_seq OWNED BY public.legal_entity.id;

ALTER TABLE ONLY public.legal_entity ALTER COLUMN id SET DEFAULT nextval('public.legal_entity_id_seq'::regclass);

ALTER TABLE ONLY public.legal_entity
    ADD CONSTRAINT legal_entity_pkey PRIMARY KEY (id);

CREATE INDEX idx_legal_entity_expiration_date ON public.legal_entity (expiration_date);
CREATE INDEX idx_legal_entity_institute_id ON public.legal_entity (institute_id);
