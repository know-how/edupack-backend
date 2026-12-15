-- ============================================================================
-- Edupack ERP - V46: Procurement
-- ============================================================================
-- Requisitions, suppliers, RFQs, comparative schedules, purchase orders,
-- variations and budget control.

CREATE TABLE IF NOT EXISTS public.procurement_supplier (
    id BIGSERIAL PRIMARY KEY, active boolean DEFAULT true, created_by varchar(255),
    created_date timestamp(6) without time zone, deleted boolean DEFAULT false,
    last_modified_by varchar(255), last_modified_date timestamp(6) without time zone, version integer,
    name varchar(120) NOT NULL, phone_number varchar(60), email varchar(120),
    address varchar(500), status varchar(30)
);

CREATE TABLE IF NOT EXISTS public.procurement_supplier_document (
    id BIGSERIAL PRIMARY KEY, active boolean DEFAULT true, created_by varchar(255),
    created_date timestamp(6) without time zone, deleted boolean DEFAULT false,
    last_modified_by varchar(255), last_modified_date timestamp(6) without time zone, version integer,
    supplier_id bigint NOT NULL, document_type varchar(120), document_url varchar(1000),
    valid_until date,
    CONSTRAINT fk_proc_supplier_document FOREIGN KEY (supplier_id)
        REFERENCES public.procurement_supplier (id) ON DELETE CASCADE
);

CREATE TABLE IF NOT EXISTS public.procurement_item_unit (
    id BIGSERIAL PRIMARY KEY, active boolean DEFAULT true, created_by varchar(255),
    created_date timestamp(6) without time zone, deleted boolean DEFAULT false,
    last_modified_by varchar(255), last_modified_date timestamp(6) without time zone, version integer,
    unit varchar(80) NOT NULL, code varchar(40)
);

CREATE TABLE IF NOT EXISTS public.procurement_configuration (
    id BIGSERIAL PRIMARY KEY, active boolean DEFAULT true, created_by varchar(255),
    created_date timestamp(6) without time zone, deleted boolean DEFAULT false,
    last_modified_by varchar(255), last_modified_date timestamp(6) without time zone, version integer,
    goods_threshold numeric(19,4), construction_threshold numeric(19,4),
    services_threshold numeric(19,4), hold_threshold integer
);

CREATE TABLE IF NOT EXISTS public.procurement_fund_type (
    id BIGSERIAL PRIMARY KEY, active boolean DEFAULT true, created_by varchar(255),
    created_date timestamp(6) without time zone, deleted boolean DEFAULT false,
    last_modified_by varchar(255), last_modified_date timestamp(6) without time zone, version integer,
    description varchar(120) NOT NULL
);

CREATE TABLE IF NOT EXISTS public.procurement_requisition_header (
    id BIGSERIAL PRIMARY KEY, active boolean DEFAULT true, created_by varchar(255),
    created_date timestamp(6) without time zone, deleted boolean DEFAULT false,
    last_modified_by varchar(255), last_modified_date timestamp(6) without time zone, version integer,
    requisition_date date NOT NULL, department_id bigint, requester varchar(120),
    status varchar(32), notes varchar(500)
);

CREATE TABLE IF NOT EXISTS public.procurement_requisition_line (
    id BIGSERIAL PRIMARY KEY, active boolean DEFAULT true, created_by varchar(255),
    created_date timestamp(6) without time zone, deleted boolean DEFAULT false,
    last_modified_by varchar(255), last_modified_date timestamp(6) without time zone, version integer,
    header_id bigint NOT NULL, item_specification varchar(500) NOT NULL,
    quantity numeric(19,4), unit_cost numeric(19,4), total_cost numeric(19,4),
    item_unit_id bigint, vote_code varchar(64), status varchar(32), priority integer,
    comments varchar(500), attachment_path varchar(1000), fund_type varchar(80),
    CONSTRAINT fk_proc_requisition_line_header FOREIGN KEY (header_id)
        REFERENCES public.procurement_requisition_header (id) ON DELETE CASCADE,
    CONSTRAINT fk_proc_requisition_line_unit FOREIGN KEY (item_unit_id)
        REFERENCES public.procurement_item_unit (id) ON DELETE SET NULL
);

CREATE TABLE IF NOT EXISTS public.procurement_requisition_history (
    id BIGSERIAL PRIMARY KEY, active boolean DEFAULT true, created_by varchar(255),
    created_date timestamp(6) without time zone, deleted boolean DEFAULT false,
    last_modified_by varchar(255), last_modified_date timestamp(6) without time zone, version integer,
    line_id bigint NOT NULL, stage varchar(64), approver varchar(120), outcome varchar(32), comments varchar(500),
    CONSTRAINT fk_proc_requisition_history_line FOREIGN KEY (line_id)
        REFERENCES public.procurement_requisition_line (id) ON DELETE CASCADE
);

CREATE TABLE IF NOT EXISTS public.procurement_rfq_header (
    id BIGSERIAL PRIMARY KEY, active boolean DEFAULT true, created_by varchar(255),
    created_date timestamp(6) without time zone, deleted boolean DEFAULT false,
    last_modified_by varchar(255), last_modified_date timestamp(6) without time zone, version integer,
    rfq_number varchar(64) NOT NULL, start_date date, end_date date, category varchar(80),
    status varchar(32), description varchar(500)
);

CREATE UNIQUE INDEX IF NOT EXISTS ux_proc_rfq_number ON public.procurement_rfq_header (rfq_number);

CREATE TABLE IF NOT EXISTS public.procurement_rfq_line (
    id BIGSERIAL PRIMARY KEY, active boolean DEFAULT true, created_by varchar(255),
    created_date timestamp(6) without time zone, deleted boolean DEFAULT false,
    last_modified_by varchar(255), last_modified_date timestamp(6) without time zone, version integer,
    rfq_id bigint NOT NULL, requisition_line_id bigint NOT NULL,
    unit_cost numeric(19,4), quantity numeric(19,4), total_cost numeric(19,4), status varchar(32),
    initial_supplier_id bigint, final_supplier_id bigint, comments varchar(500), supervisor_comments varchar(500),
    CONSTRAINT fk_proc_rfq_line_header FOREIGN KEY (rfq_id)
        REFERENCES public.procurement_rfq_header (id) ON DELETE CASCADE,
    CONSTRAINT fk_proc_rfq_line_requisition FOREIGN KEY (requisition_line_id)
        REFERENCES public.procurement_requisition_line (id) ON DELETE CASCADE,
    CONSTRAINT fk_proc_rfq_line_initial FOREIGN KEY (initial_supplier_id)
        REFERENCES public.procurement_supplier (id) ON DELETE SET NULL,
    CONSTRAINT fk_proc_rfq_line_final FOREIGN KEY (final_supplier_id)
        REFERENCES public.procurement_supplier (id) ON DELETE SET NULL
);

CREATE TABLE IF NOT EXISTS public.procurement_rfq_response (
    id BIGSERIAL PRIMARY KEY, active boolean DEFAULT true, created_by varchar(255),
    created_date timestamp(6) without time zone, deleted boolean DEFAULT false,
    last_modified_by varchar(255), last_modified_date timestamp(6) without time zone, version integer,
    rfq_id bigint NOT NULL, supplier_id bigint NOT NULL, quote_url varchar(1000),
    date_received date, notes varchar(500), status varchar(32),
    CONSTRAINT fk_proc_rfq_response_header FOREIGN KEY (rfq_id)
        REFERENCES public.procurement_rfq_header (id) ON DELETE CASCADE,
    CONSTRAINT fk_proc_rfq_response_supplier FOREIGN KEY (supplier_id)
        REFERENCES public.procurement_supplier (id) ON DELETE CASCADE
);

CREATE TABLE IF NOT EXISTS public.procurement_comparative_schedule (
    id BIGSERIAL PRIMARY KEY, active boolean DEFAULT true, created_by varchar(255),
    created_date timestamp(6) without time zone, deleted boolean DEFAULT false,
    last_modified_by varchar(255), last_modified_date timestamp(6) without time zone, version integer,
    rfq_id bigint, rfq_line_id bigint, requisition_line_id bigint, supplier_id bigint,
    amount_quoted numeric(19,4), tax varchar(32), payment_terms varchar(120),
    quote_validity varchar(120), delivery_period varchar(120), has_vat varchar(8),
    has_praz varchar(8), has_tax varchar(8), has_specs varchar(8), status varchar(32),
    CONSTRAINT fk_proc_comparative_header FOREIGN KEY (rfq_id)
        REFERENCES public.procurement_rfq_header (id) ON DELETE CASCADE,
    CONSTRAINT fk_proc_comparative_line FOREIGN KEY (rfq_line_id)
        REFERENCES public.procurement_rfq_line (id) ON DELETE CASCADE,
    CONSTRAINT fk_proc_comparative_supplier FOREIGN KEY (supplier_id)
        REFERENCES public.procurement_supplier (id) ON DELETE SET NULL
);

CREATE TABLE IF NOT EXISTS public.procurement_order_header (
    id BIGSERIAL PRIMARY KEY, active boolean DEFAULT true, created_by varchar(255),
    created_date timestamp(6) without time zone, deleted boolean DEFAULT false,
    last_modified_by varchar(255), last_modified_date timestamp(6) without time zone, version integer,
    order_number varchar(64) NOT NULL, order_date date NOT NULL, supplier_id bigint, department_id bigint,
    order_type varchar(64), vote_code varchar(64), payment_type varchar(32), payment_status varchar(32),
    delivery_status varchar(32), status varchar(32), notes varchar(500), classification varchar(32),
    delivery_address varchar(500), contract_quote varchar(64), validity varchar(64),
    total_amount numeric(19,4), tax_amount numeric(19,4),
    CONSTRAINT fk_proc_order_supplier FOREIGN KEY (supplier_id)
        REFERENCES public.procurement_supplier (id) ON DELETE SET NULL
);

CREATE UNIQUE INDEX IF NOT EXISTS ux_proc_order_number ON public.procurement_order_header (order_number);

CREATE TABLE IF NOT EXISTS public.procurement_order_line (
    id BIGSERIAL PRIMARY KEY, active boolean DEFAULT true, created_by varchar(255),
    created_date timestamp(6) without time zone, deleted boolean DEFAULT false,
    last_modified_by varchar(255), last_modified_date timestamp(6) without time zone, version integer,
    order_id bigint NOT NULL, requisition_line_id bigint, unit_cost numeric(19,4),
    quantity numeric(19,4), total_cost numeric(19,4), tax_amount numeric(19,4), status varchar(32),
    CONSTRAINT fk_proc_order_line_header FOREIGN KEY (order_id)
        REFERENCES public.procurement_order_header (id) ON DELETE CASCADE
);

CREATE TABLE IF NOT EXISTS public.procurement_order_history (
    id BIGSERIAL PRIMARY KEY, active boolean DEFAULT true, created_by varchar(255),
    created_date timestamp(6) without time zone, deleted boolean DEFAULT false,
    last_modified_by varchar(255), last_modified_date timestamp(6) without time zone, version integer,
    order_id bigint NOT NULL, stage varchar(64), outcome varchar(32), comments varchar(500), actioned_by varchar(120),
    CONSTRAINT fk_proc_order_history FOREIGN KEY (order_id)
        REFERENCES public.procurement_order_header (id) ON DELETE CASCADE
);

CREATE TABLE IF NOT EXISTS public.procurement_order_condition (
    id BIGSERIAL PRIMARY KEY, active boolean DEFAULT true, created_by varchar(255),
    created_date timestamp(6) without time zone, deleted boolean DEFAULT false,
    last_modified_by varchar(255), last_modified_date timestamp(6) without time zone, version integer,
    order_id bigint NOT NULL, condition_text varchar(500) NOT NULL,
    CONSTRAINT fk_proc_order_condition FOREIGN KEY (order_id)
        REFERENCES public.procurement_order_header (id) ON DELETE CASCADE
);

CREATE TABLE IF NOT EXISTS public.procurement_order_attachment (
    id BIGSERIAL PRIMARY KEY, active boolean DEFAULT true, created_by varchar(255),
    created_date timestamp(6) without time zone, deleted boolean DEFAULT false,
    last_modified_by varchar(255), last_modified_date timestamp(6) without time zone, version integer,
    order_id bigint NOT NULL, name varchar(255), path varchar(1000),
    CONSTRAINT fk_proc_order_attachment FOREIGN KEY (order_id)
        REFERENCES public.procurement_order_header (id) ON DELETE CASCADE
);

CREATE TABLE IF NOT EXISTS public.procurement_order_variation (
    id BIGSERIAL PRIMARY KEY, active boolean DEFAULT true, created_by varchar(255),
    created_date timestamp(6) without time zone, deleted boolean DEFAULT false,
    last_modified_by varchar(255), last_modified_date timestamp(6) without time zone, version integer,
    order_id bigint NOT NULL, amount numeric(19,4), variance numeric(19,4), variation_date date,
    type varchar(32), notes varchar(500), status varchar(32), requested_by varchar(120), approved_by varchar(120),
    CONSTRAINT fk_proc_order_variation FOREIGN KEY (order_id)
        REFERENCES public.procurement_order_header (id) ON DELETE CASCADE
);

CREATE TABLE IF NOT EXISTS public.procurement_budget_balance (
    id BIGSERIAL PRIMARY KEY, active boolean DEFAULT true, created_by varchar(255),
    created_date timestamp(6) without time zone, deleted boolean DEFAULT false,
    last_modified_by varchar(255), last_modified_date timestamp(6) without time zone, version integer,
    department_id bigint NOT NULL, balance numeric(19,4)
);

CREATE UNIQUE INDEX IF NOT EXISTS ux_proc_budget_department
    ON public.procurement_budget_balance (department_id);

CREATE TABLE IF NOT EXISTS public.procurement_budget_allocation (
    id BIGSERIAL PRIMARY KEY, active boolean DEFAULT true, created_by varchar(255),
    created_date timestamp(6) without time zone, deleted boolean DEFAULT false,
    last_modified_by varchar(255), last_modified_date timestamp(6) without time zone, version integer,
    department_id bigint, requisition_line_id bigint, credit numeric(19,4), debit numeric(19,4),
    allocated_by varchar(120)
);

CREATE INDEX IF NOT EXISTS ix_proc_order_status ON public.procurement_order_header (status);
CREATE INDEX IF NOT EXISTS ix_proc_requisition_status ON public.procurement_requisition_header (status);
CREATE INDEX IF NOT EXISTS ix_proc_rfq_status ON public.procurement_rfq_header (status);
