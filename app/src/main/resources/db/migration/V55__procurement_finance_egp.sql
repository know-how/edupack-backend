-- ============================================================================
-- Edupack ERP - V55: Procurement finance integration + eGP Zimbabwe push
-- ============================================================================
-- 1. Requisitions reference finance budgets and financial vote lines.
-- 2. RFQs track eGP (e-Government Procurement, Zimbabwe) submission state.

ALTER TABLE public.procurement_requisition_header
    ADD COLUMN IF NOT EXISTS budget_id bigint;

DO $$
BEGIN
    IF NOT EXISTS (SELECT 1 FROM pg_constraint WHERE conname = 'fk_proc_requisition_header_budget') THEN
        ALTER TABLE public.procurement_requisition_header
            ADD CONSTRAINT fk_proc_requisition_header_budget
            FOREIGN KEY (budget_id) REFERENCES public.finance_budget (id) ON DELETE SET NULL;
    END IF;
END $$;

CREATE INDEX IF NOT EXISTS ix_proc_requisition_header_budget
    ON public.procurement_requisition_header (budget_id);

ALTER TABLE public.procurement_requisition_line
    ADD COLUMN IF NOT EXISTS vote_line_id bigint;

DO $$
BEGIN
    IF NOT EXISTS (SELECT 1 FROM pg_constraint WHERE conname = 'fk_proc_requisition_line_vote_line') THEN
        ALTER TABLE public.procurement_requisition_line
            ADD CONSTRAINT fk_proc_requisition_line_vote_line
            FOREIGN KEY (vote_line_id) REFERENCES public.finance_vote_line (id) ON DELETE SET NULL;
    END IF;
END $$;

CREATE INDEX IF NOT EXISTS ix_proc_requisition_line_vote_line
    ON public.procurement_requisition_line (vote_line_id);

-- ---------------------------------------------------------------------------
-- eGP state on RFQ header
-- ---------------------------------------------------------------------------
ALTER TABLE public.procurement_rfq_header
    ADD COLUMN IF NOT EXISTS egp_status character varying(32) DEFAULT 'NOT_PUSHED';
ALTER TABLE public.procurement_rfq_header
    ADD COLUMN IF NOT EXISTS egp_reference character varying(120);
ALTER TABLE public.procurement_rfq_header
    ADD COLUMN IF NOT EXISTS egp_pushed_date date;
ALTER TABLE public.procurement_rfq_header
    ADD COLUMN IF NOT EXISTS egp_response_message character varying(1000);

UPDATE public.procurement_rfq_header
   SET egp_status = 'NOT_PUSHED'
 WHERE egp_status IS NULL;

-- ---------------------------------------------------------------------------
-- eGP integration settings (single active configuration row)
-- ---------------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS public.procurement_egp_setting (
    id                  BIGSERIAL PRIMARY KEY,
    active              boolean DEFAULT true,
    created_by          character varying(255),
    created_date        timestamp(6) without time zone,
    deleted             boolean DEFAULT false,
    last_modified_by    character varying(255),
    last_modified_date  timestamp(6) without time zone,
    version             integer,
    enabled             boolean NOT NULL DEFAULT true,
    simulation_mode     boolean NOT NULL DEFAULT true,
    environment         character varying(32) DEFAULT 'SANDBOX',
    base_url            character varying(255) DEFAULT 'https://egp.gov.zw/api/v1',
    api_key             character varying(500),
    entity_code         character varying(64),
    entity_name         character varying(255),
    publish_path        character varying(255) DEFAULT '/tenders/publish',
    default_currency    character varying(8) DEFAULT 'USD',
    default_category    character varying(120) DEFAULT 'Goods',
    timeout_seconds     integer DEFAULT 30
);

INSERT INTO public.procurement_egp_setting
    (enabled, simulation_mode, environment, base_url, publish_path,
     default_currency, default_category, timeout_seconds, active, deleted)
SELECT true, true, 'SANDBOX', 'https://egp.gov.zw/api/v1', '/tenders/publish',
       'USD', 'Goods', 30, true, false
WHERE NOT EXISTS (SELECT 1 FROM public.procurement_egp_setting WHERE deleted = false);

-- ---------------------------------------------------------------------------
-- eGP submission audit log
-- ---------------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS public.procurement_egp_submission (
    id                  BIGSERIAL PRIMARY KEY,
    active              boolean DEFAULT true,
    created_by          character varying(255),
    created_date        timestamp(6) without time zone,
    deleted             boolean DEFAULT false,
    last_modified_by    character varying(255),
    last_modified_date  timestamp(6) without time zone,
    version             integer,
    rfq_id              bigint NOT NULL,
    status              character varying(32) NOT NULL,
    reference           character varying(120),
    request_payload     text,
    response_body       text,
    error_message       character varying(1000),
    http_status         integer,
    attempted_by        character varying(120),
    attempted_date      timestamp(6) without time zone,
    CONSTRAINT fk_proc_egp_submission_rfq FOREIGN KEY (rfq_id)
        REFERENCES public.procurement_rfq_header (id) ON DELETE CASCADE
);

CREATE INDEX IF NOT EXISTS ix_proc_egp_submission_rfq
    ON public.procurement_egp_submission (rfq_id);
