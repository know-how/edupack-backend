-- ============================================================================
-- V80: Fees Management vertical slice
-- ----------------------------------------------------------------------------
-- FeeItem: category, GL account, refundable rename
-- FeeStructure: currency, year of study, category, lifecycle/version, dates
-- FeeStructureItem: mandatory, frequency, due offset, sort order
-- Discount: value/dates/approval + applicable fee items
-- StudentDiscount, FeeWaiver
-- ============================================================================
DO $$
BEGIN
    IF EXISTS (SELECT 1 FROM information_schema.columns
               WHERE table_schema = 'public' AND table_name = 'fee_item' AND column_name = 'is_refundable')
       AND NOT EXISTS (SELECT 1 FROM information_schema.columns
                       WHERE table_schema = 'public' AND table_name = 'fee_item' AND column_name = 'refundable') THEN
        ALTER TABLE public.fee_item RENAME COLUMN is_refundable TO refundable;
    END IF;
END $$;

ALTER TABLE public.fee_item ADD COLUMN IF NOT EXISTS refundable boolean DEFAULT false;
ALTER TABLE public.fee_item ADD COLUMN IF NOT EXISTS category character varying(32) DEFAULT 'OTHER';
ALTER TABLE public.fee_item ADD COLUMN IF NOT EXISTS gl_account_id bigint;

UPDATE public.fee_item
SET category = CASE
    WHEN upper(fee_code) LIKE '%TUITION%' THEN 'TUITION'
    WHEN upper(fee_code) LIKE '%HOSTEL%' OR upper(name) LIKE '%ACCOMMODATION%' THEN 'ACCOMMODATION'
    WHEN upper(fee_code) LIKE '%EXAM%' OR upper(name) LIKE '%EXAM%' THEN 'EXAMINATION'
    WHEN upper(fee_code) LIKE '%REG%' OR upper(fee_code) LIKE '%LEVY%' OR upper(fee_code) LIKE '%LAB%' THEN 'LEVY'
    ELSE COALESCE(NULLIF(category, 'OTHER'), 'OTHER')
END
WHERE category IS NULL OR category = 'OTHER';

UPDATE public.fee_item fi
SET gl_account_id = coa.id
FROM public.chart_of_accounts coa
WHERE fi.gl_account_id IS NULL
  AND coa.deleted = false
  AND coa.account_number = CASE
      WHEN fi.category = 'TUITION' THEN '4100'
      WHEN fi.category = 'ACCOMMODATION' THEN '4200'
      WHEN fi.category IN ('EXAMINATION', 'LEVY') THEN '4300'
      ELSE '4400'
  END;

ALTER TABLE public.fee_item ALTER COLUMN category SET NOT NULL;
ALTER TABLE public.fee_item ALTER COLUMN refundable SET DEFAULT false;
CREATE INDEX IF NOT EXISTS idx_fee_item_gl_account ON public.fee_item(gl_account_id);
CREATE INDEX IF NOT EXISTS idx_fee_item_category ON public.fee_item(category);

DO $$
BEGIN
    IF NOT EXISTS (SELECT 1 FROM pg_constraint WHERE conname = 'fk_fee_item_gl_account') THEN
        ALTER TABLE public.fee_item
            ADD CONSTRAINT fk_fee_item_gl_account FOREIGN KEY (gl_account_id) REFERENCES public.chart_of_accounts(id);
    END IF;
    IF NOT EXISTS (SELECT 1 FROM pg_constraint WHERE conname = 'ck_fee_item_category') THEN
        ALTER TABLE public.fee_item
            ADD CONSTRAINT ck_fee_item_category CHECK (category IN ('TUITION','ACCOMMODATION','EXAMINATION','LEVY','OTHER'));
    END IF;
    IF NOT EXISTS (SELECT 1 FROM pg_constraint WHERE conname = 'ck_fee_item_gl_account_required') THEN
        ALTER TABLE public.fee_item
            ADD CONSTRAINT ck_fee_item_gl_account_required CHECK (gl_account_id IS NOT NULL);
    END IF;
END $$;

-- Fee structure ---------------------------------------------------------------
ALTER TABLE public.fee_structure ADD COLUMN IF NOT EXISTS currency_id bigint;
ALTER TABLE public.fee_structure ADD COLUMN IF NOT EXISTS year_of_study integer DEFAULT 1;
ALTER TABLE public.fee_structure ADD COLUMN IF NOT EXISTS student_category character varying(30) DEFAULT 'LOCAL';
ALTER TABLE public.fee_structure ADD COLUMN IF NOT EXISTS status character varying(20) DEFAULT 'ACTIVE';
ALTER TABLE public.fee_structure ADD COLUMN IF NOT EXISTS structure_version integer DEFAULT 1;
ALTER TABLE public.fee_structure ADD COLUMN IF NOT EXISTS effective_from date;
ALTER TABLE public.fee_structure ADD COLUMN IF NOT EXISTS effective_to date;

UPDATE public.fee_structure fs
SET currency_id = COALESCE(
    (SELECT id FROM public.system_currency WHERE default_currency = true AND deleted = false ORDER BY id LIMIT 1),
    (SELECT id FROM public.system_currency WHERE code = 'USD' AND deleted = false LIMIT 1),
    (SELECT id FROM public.system_currency WHERE deleted = false ORDER BY id LIMIT 1)
)
WHERE fs.currency_id IS NULL;

UPDATE public.fee_structure
SET year_of_study = 1 WHERE year_of_study IS NULL OR year_of_study < 1;
UPDATE public.fee_structure
SET student_category = 'LOCAL' WHERE student_category IS NULL OR student_category = '';
UPDATE public.fee_structure
SET status = 'ACTIVE' WHERE status IS NULL OR status = '';
UPDATE public.fee_structure
SET structure_version = 1 WHERE structure_version IS NULL OR structure_version < 1;
UPDATE public.fee_structure
SET effective_from = COALESCE(created_date::date, CURRENT_DATE) WHERE effective_from IS NULL;

ALTER TABLE public.fee_structure ALTER COLUMN year_of_study SET DEFAULT 1;
ALTER TABLE public.fee_structure ALTER COLUMN student_category SET DEFAULT 'LOCAL';
ALTER TABLE public.fee_structure ALTER COLUMN status SET DEFAULT 'ACTIVE';
ALTER TABLE public.fee_structure ALTER COLUMN structure_version SET DEFAULT 1;

CREATE INDEX IF NOT EXISTS idx_fee_structure_currency ON public.fee_structure(currency_id);
CREATE INDEX IF NOT EXISTS idx_fee_structure_status ON public.fee_structure(status);
CREATE INDEX IF NOT EXISTS idx_fee_structure_lookup
    ON public.fee_structure(program_id, admission_academic_year_id, status);
CREATE UNIQUE INDEX IF NOT EXISTS uk_fee_structure_identity
    ON public.fee_structure(program_id, admission_academic_year_id, year_of_study, student_category, currency_id, structure_version)
    WHERE deleted = false;

DO $$
BEGIN
    IF NOT EXISTS (SELECT 1 FROM pg_constraint WHERE conname = 'fk_fee_structure_currency') THEN
        ALTER TABLE public.fee_structure
            ADD CONSTRAINT fk_fee_structure_currency FOREIGN KEY (currency_id) REFERENCES public.system_currency(id);
    END IF;
    IF NOT EXISTS (SELECT 1 FROM pg_constraint WHERE conname = 'ck_fee_structure_status') THEN
        ALTER TABLE public.fee_structure
            ADD CONSTRAINT ck_fee_structure_status CHECK (status IN ('DRAFT','ACTIVE','ARCHIVED'));
    END IF;
    IF NOT EXISTS (SELECT 1 FROM pg_constraint WHERE conname = 'ck_fee_structure_year') THEN
        ALTER TABLE public.fee_structure
            ADD CONSTRAINT ck_fee_structure_year CHECK (year_of_study > 0);
    END IF;
    IF NOT EXISTS (SELECT 1 FROM pg_constraint WHERE conname = 'ck_fee_structure_dates') THEN
        ALTER TABLE public.fee_structure
            ADD CONSTRAINT ck_fee_structure_dates CHECK (effective_to IS NULL OR effective_from IS NULL OR effective_to >= effective_from);
    END IF;
END $$;

-- Fee structure items ---------------------------------------------------------
ALTER TABLE public.fee_structure_item ADD COLUMN IF NOT EXISTS mandatory boolean DEFAULT true;
ALTER TABLE public.fee_structure_item ADD COLUMN IF NOT EXISTS billing_frequency character varying(30) DEFAULT 'PER_YEAR';
ALTER TABLE public.fee_structure_item ADD COLUMN IF NOT EXISTS due_offset_days integer DEFAULT 0;
ALTER TABLE public.fee_structure_item ADD COLUMN IF NOT EXISTS sort_order integer DEFAULT 0;

UPDATE public.fee_structure_item SET mandatory = true WHERE mandatory IS NULL;
UPDATE public.fee_structure_item SET billing_frequency = 'PER_YEAR' WHERE billing_frequency IS NULL OR billing_frequency = '';
UPDATE public.fee_structure_item SET due_offset_days = 0 WHERE due_offset_days IS NULL;
UPDATE public.fee_structure_item SET sort_order = 0 WHERE sort_order IS NULL;

UPDATE public.fee_structure_item fsi
SET sort_order = ranked.rn
FROM (
    SELECT id, row_number() OVER (PARTITION BY fee_structure_id ORDER BY id) - 1 AS rn
    FROM public.fee_structure_item WHERE deleted = false
) ranked
WHERE fsi.id = ranked.id AND fsi.sort_order = 0;

ALTER TABLE public.fee_structure_item ALTER COLUMN mandatory SET DEFAULT true;
ALTER TABLE public.fee_structure_item ALTER COLUMN billing_frequency SET DEFAULT 'PER_YEAR';
CREATE INDEX IF NOT EXISTS idx_fee_structure_item_order
    ON public.fee_structure_item(fee_structure_id, sort_order);

DO $$
BEGIN
    IF NOT EXISTS (SELECT 1 FROM pg_constraint WHERE conname = 'ck_fee_structure_item_frequency') THEN
        ALTER TABLE public.fee_structure_item
            ADD CONSTRAINT ck_fee_structure_item_frequency
                CHECK (billing_frequency IN ('ONCE_OFF','PER_SEMESTER','PER_YEAR'));
    END IF;
    IF NOT EXISTS (SELECT 1 FROM pg_constraint WHERE conname = 'ck_fee_structure_item_amount_positive') THEN
        ALTER TABLE public.fee_structure_item
            ADD CONSTRAINT ck_fee_structure_item_amount_positive CHECK (amount > 0);
    END IF;
END $$;

-- Discounts -------------------------------------------------------------------
ALTER TABLE public.discount ADD COLUMN IF NOT EXISTS name character varying(255);
ALTER TABLE public.discount ADD COLUMN IF NOT EXISTS value numeric(19,4) DEFAULT 0;
ALTER TABLE public.discount ADD COLUMN IF NOT EXISTS valid_from date;
ALTER TABLE public.discount ADD COLUMN IF NOT EXISTS valid_to date;
ALTER TABLE public.discount ADD COLUMN IF NOT EXISTS requires_approval boolean DEFAULT false;
ALTER TABLE public.discount ADD COLUMN IF NOT EXISTS active boolean DEFAULT true;

UPDATE public.discount SET name = COALESCE(NULLIF(name, ''), code) WHERE name IS NULL OR name = '';
UPDATE public.discount SET value = 0 WHERE value IS NULL;
UPDATE public.discount SET discount_type = COALESCE(NULLIF(discount_type, ''), 'PERCENTAGE') WHERE discount_type IS NULL OR discount_type = '';
UPDATE public.discount SET requires_approval = false WHERE requires_approval IS NULL;
UPDATE public.discount SET active = true WHERE active IS NULL;
ALTER TABLE public.discount ALTER COLUMN name SET NOT NULL;
ALTER TABLE public.discount ALTER COLUMN active SET DEFAULT true;

CREATE TABLE IF NOT EXISTS public.discount_fee_item (
    discount_id bigint NOT NULL REFERENCES public.discount(id) ON DELETE CASCADE,
    fee_item_id bigint NOT NULL REFERENCES public.fee_item(id) ON DELETE CASCADE,
    PRIMARY KEY (discount_id, fee_item_id)
);

-- Student discounts -----------------------------------------------------------
CREATE TABLE IF NOT EXISTS public.fee_student_discount (
    id BIGSERIAL PRIMARY KEY,
    created_by character varying(255),
    last_modified_by character varying(255),
    created_date timestamp without time zone,
    last_modified_date timestamp without time zone,
    version integer DEFAULT 0,
    deleted boolean DEFAULT false,
    active boolean DEFAULT true,
    tenant_id bigint DEFAULT 1,
    student_id bigint NOT NULL REFERENCES public.admission_student(id),
    discount_id bigint NOT NULL REFERENCES public.discount(id),
    academic_year_id bigint REFERENCES public.admission_academic_year(id),
    approved_by bigint REFERENCES public.users(id),
    status character varying(30) NOT NULL DEFAULT 'PENDING',
    reason character varying(1000),
    applied_at timestamp without time zone DEFAULT now(),
    approved_at timestamp without time zone
);
CREATE INDEX IF NOT EXISTS idx_fee_student_discount_student ON public.fee_student_discount(student_id, status);
CREATE UNIQUE INDEX IF NOT EXISTS uk_fee_student_discount
    ON public.fee_student_discount(student_id, discount_id, academic_year_id)
    WHERE deleted = false;

-- Fee waivers -----------------------------------------------------------------
CREATE TABLE IF NOT EXISTS public.fee_waiver (
    id BIGSERIAL PRIMARY KEY,
    created_by character varying(255),
    last_modified_by character varying(255),
    created_date timestamp without time zone,
    last_modified_date timestamp without time zone,
    version integer DEFAULT 0,
    deleted boolean DEFAULT false,
    active boolean DEFAULT true,
    tenant_id bigint DEFAULT 1,
    student_id bigint NOT NULL REFERENCES public.admission_student(id),
    fee_structure_item_id bigint NOT NULL REFERENCES public.fee_structure_item(id),
    amount numeric(19,4) NOT NULL,
    reason character varying(1000),
    approved_by bigint REFERENCES public.users(id),
    status character varying(30) NOT NULL DEFAULT 'PENDING',
    approved_at timestamp without time zone
);
CREATE INDEX IF NOT EXISTS idx_fee_waiver_student ON public.fee_waiver(student_id, status);
CREATE INDEX IF NOT EXISTS idx_fee_waiver_item ON public.fee_waiver(fee_structure_item_id);
