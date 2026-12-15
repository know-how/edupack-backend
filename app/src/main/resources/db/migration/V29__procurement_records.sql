-- ============================================================================
-- Edupack ERP - V29: Procurement operational records
-- ============================================================================

CREATE TABLE IF NOT EXISTS public.procurement_requisition_record (
    id                  BIGSERIAL PRIMARY KEY,
    active              boolean DEFAULT true,
    created_by          character varying(255),
    created_date        timestamp(6) without time zone,
    deleted             boolean DEFAULT false,
    last_modified_by    character varying(255),
    last_modified_date  timestamp(6) without time zone,
    version             integer,
    reference           character varying(64) NOT NULL,
    title               character varying(255) NOT NULL,
    department          character varying(120),
    amount              numeric(19,4) DEFAULT 0,
    status              character varying(32) NOT NULL DEFAULT 'PENDING',
    request_date        date,
    notes               character varying(500)
);

CREATE TABLE IF NOT EXISTS public.procurement_purchase_order_record (
    id                  BIGSERIAL PRIMARY KEY,
    active              boolean DEFAULT true,
    created_by          character varying(255),
    created_date        timestamp(6) without time zone,
    deleted             boolean DEFAULT false,
    last_modified_by    character varying(255),
    last_modified_date  timestamp(6) without time zone,
    version             integer,
    order_number        character varying(64) NOT NULL,
    supplier            character varying(160) NOT NULL,
    total               numeric(19,4) DEFAULT 0,
    status              character varying(32) NOT NULL DEFAULT 'DRAFT',
    order_date          date
);

CREATE UNIQUE INDEX IF NOT EXISTS uk_procurement_requisition_reference
    ON public.procurement_requisition_record (reference);
CREATE UNIQUE INDEX IF NOT EXISTS uk_procurement_purchase_order_number
    ON public.procurement_purchase_order_record (order_number);
