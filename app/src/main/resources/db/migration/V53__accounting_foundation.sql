-- ============================================================================
-- Edupack ERP - V53: Accounting foundations (ported from lads Accounting)
-- ============================================================================
-- Chart-of-accounts classification hierarchy (classes -> sub-classes ->
-- categories), extended chart-of-accounts attributes, and a fuller university
-- chart of accounts. Also adds the fiscal_period mapped field support.

CREATE TABLE IF NOT EXISTS public.finance_category_class (
    id                  BIGSERIAL PRIMARY KEY,
    active              boolean DEFAULT true,
    created_by          character varying(255),
    created_date        timestamp(6) without time zone,
    deleted             boolean DEFAULT false,
    last_modified_by    character varying(255),
    last_modified_date  timestamp(6) without time zone,
    version             integer,
    name                character varying(160) NOT NULL,
    reporting_order     integer NOT NULL DEFAULT 0,
    is_debit            boolean NOT NULL DEFAULT true,
    is_system           boolean NOT NULL DEFAULT false,
    type                character varying(32)
);

CREATE INDEX IF NOT EXISTS ix_fin_category_class_order
    ON public.finance_category_class (reporting_order);

CREATE TABLE IF NOT EXISTS public.finance_category_sub_class (
    id                              BIGSERIAL PRIMARY KEY,
    active                          boolean DEFAULT true,
    created_by                      character varying(255),
    created_date                    timestamp(6) without time zone,
    deleted                         boolean DEFAULT false,
    last_modified_by                character varying(255),
    last_modified_date              timestamp(6) without time zone,
    version                         integer,
    name                            character varying(160) NOT NULL,
    financial_category_class_id     bigint NOT NULL,
    CONSTRAINT fk_fin_sub_class_class FOREIGN KEY (financial_category_class_id)
        REFERENCES public.finance_category_class (id) ON DELETE CASCADE
);

CREATE INDEX IF NOT EXISTS ix_fin_sub_class_class
    ON public.finance_category_sub_class (financial_category_class_id);

CREATE TABLE IF NOT EXISTS public.finance_account_category (
    id                                  BIGSERIAL PRIMARY KEY,
    active                              boolean DEFAULT true,
    created_by                          character varying(255),
    created_date                        timestamp(6) without time zone,
    deleted                             boolean DEFAULT false,
    last_modified_by                    character varying(255),
    last_modified_date                  timestamp(6) without time zone,
    version                             integer,
    name                                character varying(160) NOT NULL,
    financial_category_sub_class_id     bigint NOT NULL,
    reporting_order                     character varying(20),
    CONSTRAINT fk_fin_category_sub_class FOREIGN KEY (financial_category_sub_class_id)
        REFERENCES public.finance_category_sub_class (id) ON DELETE CASCADE
);

CREATE INDEX IF NOT EXISTS ix_fin_category_sub_class
    ON public.finance_account_category (financial_category_sub_class_id);

ALTER TABLE public.chart_of_accounts
    ADD COLUMN IF NOT EXISTS financial_category_class_id bigint;
ALTER TABLE public.chart_of_accounts
    ADD COLUMN IF NOT EXISTS financial_category_sub_class_id bigint;
ALTER TABLE public.chart_of_accounts
    ADD COLUMN IF NOT EXISTS financial_category_id bigint;
ALTER TABLE public.chart_of_accounts
    ADD COLUMN IF NOT EXISTS billable boolean;
ALTER TABLE public.chart_of_accounts
    ADD COLUMN IF NOT EXISTS taxable boolean;
ALTER TABLE public.chart_of_accounts
    ADD COLUMN IF NOT EXISTS status character varying(32);
ALTER TABLE public.chart_of_accounts
    ADD COLUMN IF NOT EXISTS type character varying(32);
ALTER TABLE public.chart_of_accounts
    ADD COLUMN IF NOT EXISTS bank_account character varying(120);
ALTER TABLE public.chart_of_accounts
    ADD COLUMN IF NOT EXISTS scope character varying(64);
ALTER TABLE public.chart_of_accounts
    ADD COLUMN IF NOT EXISTS price numeric(19,4);

DO $$
BEGIN
    IF NOT EXISTS (SELECT 1 FROM pg_constraint WHERE conname = 'fk_coa_fin_class') THEN
        ALTER TABLE public.chart_of_accounts ADD CONSTRAINT fk_coa_fin_class
            FOREIGN KEY (financial_category_class_id) REFERENCES public.finance_category_class (id);
    END IF;
    IF NOT EXISTS (SELECT 1 FROM pg_constraint WHERE conname = 'fk_coa_fin_sub_class') THEN
        ALTER TABLE public.chart_of_accounts ADD CONSTRAINT fk_coa_fin_sub_class
            FOREIGN KEY (financial_category_sub_class_id) REFERENCES public.finance_category_sub_class (id);
    END IF;
    IF NOT EXISTS (SELECT 1 FROM pg_constraint WHERE conname = 'fk_coa_fin_category') THEN
        ALTER TABLE public.chart_of_accounts ADD CONSTRAINT fk_coa_fin_category
            FOREIGN KEY (financial_category_id) REFERENCES public.finance_account_category (id);
    END IF;
END $$;

CREATE INDEX IF NOT EXISTS ix_coa_fin_class
    ON public.chart_of_accounts (financial_category_class_id);
CREATE INDEX IF NOT EXISTS ix_coa_fin_sub_class
    ON public.chart_of_accounts (financial_category_sub_class_id);

-- ---------------------------------------------------------------------------
-- Seed accounting classification hierarchy
-- ---------------------------------------------------------------------------
INSERT INTO public.finance_category_class (name, reporting_order, is_debit, is_system, type, active, deleted)
SELECT v.name, v.reporting_order, v.is_debit, true, v.type, true, false
FROM (VALUES
    ('Assets', 1, true, 'BALANCE_SHEET'),
    ('Liabilities', 2, false, 'BALANCE_SHEET'),
    ('Equity', 3, false, 'BALANCE_SHEET'),
    ('Revenue', 4, false, 'INCOME_STATEMENT'),
    ('Expenses', 5, true, 'INCOME_STATEMENT')
) AS v(name, reporting_order, is_debit, type)
WHERE NOT EXISTS (SELECT 1 FROM public.finance_category_class c WHERE c.name = v.name);

INSERT INTO public.finance_category_sub_class (name, financial_category_class_id, active, deleted)
SELECT v.name, c.id, true, false
FROM (VALUES
    ('Current Assets', 'Assets'),
    ('Non-Current Assets', 'Assets'),
    ('Current Liabilities', 'Liabilities'),
    ('Equity', 'Equity'),
    ('Operating Revenue', 'Revenue'),
    ('Operating Expenses', 'Expenses')
) AS v(name, class_name)
JOIN public.finance_category_class c ON c.name = v.class_name
WHERE NOT EXISTS (
    SELECT 1 FROM public.finance_category_sub_class s
    WHERE s.name = v.name AND s.financial_category_class_id = c.id
);

INSERT INTO public.finance_account_category (name, financial_category_sub_class_id, reporting_order, active, deleted)
SELECT v.name, s.id, v.reporting_order, true, false
FROM (VALUES
    ('Cash and Bank', 'Current Assets', 'High'),
    ('Receivables', 'Current Assets', 'High'),
    ('Inventory', 'Current Assets', 'Medium'),
    ('Prepayments', 'Current Assets', 'Medium'),
    ('Fixed Assets', 'Non-Current Assets', 'High'),
    ('Payables', 'Current Liabilities', 'High'),
    ('Accrued Liabilities', 'Current Liabilities', 'Medium'),
    ('Unearned Revenue', 'Current Liabilities', 'Medium'),
    ('Accumulated Fund', 'Equity', 'High'),
    ('Fee Revenue', 'Operating Revenue', 'High'),
    ('Other Revenue', 'Operating Revenue', 'Medium'),
    ('Operating Expenses', 'Operating Expenses', 'High')
) AS v(name, sub_class_name, reporting_order)
JOIN public.finance_category_sub_class s ON s.name = v.sub_class_name
WHERE NOT EXISTS (
    SELECT 1 FROM public.finance_account_category k
    WHERE k.name = v.name AND k.financial_category_sub_class_id = s.id
);

-- ---------------------------------------------------------------------------
-- Seed an extended university chart of accounts
-- ---------------------------------------------------------------------------
INSERT INTO public.chart_of_accounts
    (account_number, account_name, account_type, normal_balance, description,
     is_postable, is_control, active, deleted)
SELECT v.account_number, v.account_name, v.account_type, v.normal_balance, v.description,
       true, false, true, false
FROM (VALUES
    ('1400', 'Inventory', 'ASSET', 'DEBIT', 'Consumables, stationery and stores inventory'),
    ('1500', 'Property, Plant and Equipment', 'ASSET', 'DEBIT', 'Cost of property, plant and equipment'),
    ('1600', 'Accumulated Depreciation', 'ASSET', 'CREDIT', 'Accumulated depreciation on fixed assets'),
    ('1700', 'Prepayments', 'ASSET', 'DEBIT', 'Prepaid expenses and deposits'),
    ('2400', 'Accrued Expenses', 'LIABILITY', 'CREDIT', 'Expenses incurred but not yet paid'),
    ('2500', 'Statutory Deductions Payable', 'LIABILITY', 'CREDIT', 'PAYE, NSSA and other statutory liabilities'),
    ('3100', 'Retained Earnings', 'EQUITY', 'CREDIT', 'Cumulative retained surplus'),
    ('4400', 'Other Income', 'REVENUE', 'CREDIT', 'Sundry and miscellaneous income'),
    ('4500', 'Interest Income', 'REVENUE', 'CREDIT', 'Interest earned on bank balances'),
    ('5500', 'Salaries and Wages', 'EXPENSE', 'DEBIT', 'Staff salaries, wages and allowances'),
    ('5600', 'Utilities', 'EXPENSE', 'DEBIT', 'Water, electricity and utility charges'),
    ('5700', 'Repairs and Maintenance', 'EXPENSE', 'DEBIT', 'Repairs and maintenance of facilities'),
    ('5800', 'Stationery and Consumables', 'EXPENSE', 'DEBIT', 'Stationery and office consumables'),
    ('5900', 'Travel and Transport', 'EXPENSE', 'DEBIT', 'Local and foreign travel and transport'),
    ('6000', 'Professional Fees', 'EXPENSE', 'DEBIT', 'Audit, legal and consultancy fees'),
    ('6100', 'Bank Charges', 'EXPENSE', 'DEBIT', 'Bank charges and commissions'),
    ('6200', 'Rent Expense', 'EXPENSE', 'DEBIT', 'Rent and lease charges'),
    ('6300', 'Insurance Expense', 'EXPENSE', 'DEBIT', 'Insurance premiums'),
    ('6400', 'Cleaning and Security', 'EXPENSE', 'DEBIT', 'Cleaning and security services'),
    ('6500', 'ICT and Communication', 'EXPENSE', 'DEBIT', 'Internet, telephony, software and ICT services')
) AS v(account_number, account_name, account_type, normal_balance, description)
WHERE NOT EXISTS (
    SELECT 1 FROM public.chart_of_accounts c WHERE c.account_number = v.account_number
);

-- Ledger accounts for the newly added COA rows in every OPEN fiscal year.
INSERT INTO public.ledger_account
    (account_number, account_name, account_type, normal_balance,
     opening_balance, current_balance, fiscal_year_id, parent_account_id, description)
SELECT c.account_number, c.account_name, c.account_type, c.normal_balance,
       0, 0, fy.id, c.id, c.description
FROM public.chart_of_accounts c
CROSS JOIN public.fiscal_year fy
WHERE fy.status = 'OPEN'
  AND NOT EXISTS (
      SELECT 1 FROM public.ledger_account la
      WHERE la.account_number = c.account_number AND la.fiscal_year_id = fy.id
  );

-- ---------------------------------------------------------------------------
-- Backfill classification on existing chart of accounts
-- ---------------------------------------------------------------------------
UPDATE public.chart_of_accounts c
   SET financial_category_class_id = k.id
  FROM public.finance_category_class k
 WHERE c.financial_category_class_id IS NULL
   AND k.name = CASE c.account_type
        WHEN 'ASSET' THEN 'Assets'
        WHEN 'LIABILITY' THEN 'Liabilities'
        WHEN 'EQUITY' THEN 'Equity'
        WHEN 'REVENUE' THEN 'Revenue'
        WHEN 'EXPENSE' THEN 'Expenses'
        ELSE NULL END;

UPDATE public.chart_of_accounts c
   SET financial_category_sub_class_id = s.id
  FROM public.finance_category_sub_class s
 WHERE c.financial_category_sub_class_id IS NULL
   AND s.financial_category_class_id = c.financial_category_class_id
   AND s.name = CASE c.account_type
        WHEN 'ASSET' THEN CASE WHEN c.account_number LIKE '15%' OR c.account_number LIKE '16%'
                               THEN 'Non-Current Assets' ELSE 'Current Assets' END
        WHEN 'LIABILITY' THEN 'Current Liabilities'
        WHEN 'EQUITY' THEN 'Equity'
        WHEN 'REVENUE' THEN 'Operating Revenue'
        WHEN 'EXPENSE' THEN 'Operating Expenses'
        ELSE NULL END;

UPDATE public.chart_of_accounts c
   SET financial_category_id = k.id
  FROM public.finance_account_category k
  JOIN public.finance_category_sub_class s ON s.id = k.financial_category_sub_class_id
 WHERE c.financial_category_id IS NULL
   AND s.financial_category_class_id = c.financial_category_class_id
   AND k.name = CASE
        WHEN c.account_number = '1100' THEN 'Receivables'
        WHEN c.account_number = '1200' THEN 'Cash and Bank'
        WHEN c.account_number = '1300' THEN 'Cash and Bank'
        WHEN c.account_number = '1400' THEN 'Inventory'
        WHEN c.account_number = '1700' THEN 'Prepayments'
        WHEN c.account_number IN ('1500', '1600') THEN 'Fixed Assets'
        WHEN c.account_number = '2100' THEN 'Payables'
        WHEN c.account_number IN ('2200', '2300') THEN 'Unearned Revenue'
        WHEN c.account_number IN ('2400', '2500') THEN 'Accrued Liabilities'
        WHEN c.account_type = 'EQUITY' THEN 'Accumulated Fund'
        WHEN c.account_type = 'REVENUE' AND c.account_number LIKE '41%' THEN 'Fee Revenue'
        WHEN c.account_type = 'REVENUE' THEN 'Other Revenue'
        WHEN c.account_type = 'EXPENSE' THEN 'Operating Expenses'
        ELSE NULL END;

UPDATE public.chart_of_accounts
   SET status = 'ACTIVE'
 WHERE status IS NULL;
