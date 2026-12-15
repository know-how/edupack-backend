-- ============================================================================
-- Edupack ERP - V28: Fees Management schema
-- ============================================================================
-- Fee items, programme/academic-year fee structures, structure lines and
-- discounts. Kept idempotent for databases where the module never ran.
-- ============================================================================

CREATE TABLE IF NOT EXISTS public.fee_item (
    id                  BIGSERIAL PRIMARY KEY,
    active              boolean DEFAULT true,
    created_by          character varying(255),
    created_date        timestamp(6) without time zone,
    deleted             boolean DEFAULT false,
    last_modified_by    character varying(255),
    last_modified_date  timestamp(6) without time zone,
    version             integer,
    fee_code            character varying(255) NOT NULL,
    name                character varying(255),
    description         character varying(255),
    is_refundable       boolean DEFAULT false
);

CREATE TABLE IF NOT EXISTS public.discount (
    id                  BIGSERIAL PRIMARY KEY,
    active              boolean DEFAULT true,
    created_by          character varying(255),
    created_date        timestamp(6) without time zone,
    deleted             boolean DEFAULT false,
    last_modified_by    character varying(255),
    last_modified_date  timestamp(6) without time zone,
    version             integer,
    code                character varying(255) NOT NULL,
    description         character varying(255),
    discount_type       character varying(32)
);

CREATE TABLE IF NOT EXISTS public.fee_structure (
    id                              BIGSERIAL PRIMARY KEY,
    active                          boolean DEFAULT true,
    created_by                      character varying(255),
    created_date                    timestamp(6) without time zone,
    deleted                         boolean DEFAULT false,
    last_modified_by                character varying(255),
    last_modified_date              timestamp(6) without time zone,
    version                         integer,
    name                            character varying(255),
    program_id                      bigint,
    admission_academic_year_id      bigint
);

CREATE TABLE IF NOT EXISTS public.fee_structure_item (
    id                  BIGSERIAL PRIMARY KEY,
    active              boolean DEFAULT true,
    created_by          character varying(255),
    created_date        timestamp(6) without time zone,
    deleted             boolean DEFAULT false,
    last_modified_by    character varying(255),
    last_modified_date  timestamp(6) without time zone,
    version             integer,
    amount              numeric(19,4) NOT NULL,
    fee_structure_id    bigint,
    fee_item_id         bigint
);

CREATE UNIQUE INDEX IF NOT EXISTS uk_fee_item_code ON public.fee_item (fee_code);
CREATE UNIQUE INDEX IF NOT EXISTS uk_discount_code ON public.discount (code);
CREATE INDEX IF NOT EXISTS idx_fee_structure_item_structure ON public.fee_structure_item (fee_structure_id);
CREATE INDEX IF NOT EXISTS idx_fee_structure_item_item ON public.fee_structure_item (fee_item_id);

DO $$
BEGIN
    IF NOT EXISTS (SELECT 1 FROM pg_constraint WHERE conname = 'fk_fee_structure_program') THEN
        ALTER TABLE public.fee_structure
            ADD CONSTRAINT fk_fee_structure_program
            FOREIGN KEY (program_id) REFERENCES public.curriculum_program (id);
    END IF;
    IF NOT EXISTS (SELECT 1 FROM pg_constraint WHERE conname = 'fk_fee_structure_year') THEN
        ALTER TABLE public.fee_structure
            ADD CONSTRAINT fk_fee_structure_year
            FOREIGN KEY (admission_academic_year_id) REFERENCES public.admission_academic_year (id);
    END IF;
    IF NOT EXISTS (SELECT 1 FROM pg_constraint WHERE conname = 'fk_fee_structure_item_structure') THEN
        ALTER TABLE public.fee_structure_item
            ADD CONSTRAINT fk_fee_structure_item_structure
            FOREIGN KEY (fee_structure_id) REFERENCES public.fee_structure (id);
    END IF;
    IF NOT EXISTS (SELECT 1 FROM pg_constraint WHERE conname = 'fk_fee_structure_item_item') THEN
        ALTER TABLE public.fee_structure_item
            ADD CONSTRAINT fk_fee_structure_item_item
            FOREIGN KEY (fee_item_id) REFERENCES public.fee_item (id);
    END IF;
END $$;

INSERT INTO public.fee_item (fee_code, name, description, is_refundable, active, deleted)
SELECT 'TUITION', 'Tuition Fee', 'Core tuition charge', false, true, false
WHERE NOT EXISTS (SELECT 1 FROM public.fee_item WHERE fee_code = 'TUITION');
INSERT INTO public.fee_item (fee_code, name, description, is_refundable, active, deleted)
SELECT 'EXAM', 'Examination Fee', 'Examination charge', false, true, false
WHERE NOT EXISTS (SELECT 1 FROM public.fee_item WHERE fee_code = 'EXAM');
INSERT INTO public.discount (code, description, discount_type, active, deleted)
SELECT 'EARLY', 'Early payment discount', 'PERCENTAGE', true, false
WHERE NOT EXISTS (SELECT 1 FROM public.discount WHERE code = 'EARLY');
