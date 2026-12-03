-- ============================================================================
-- V4__seed_financial_reference_data.sql
-- Edupack ERP — Financial reference data seed
--
-- Seeds:
--   1. Chart of Accounts (tuition, hostel, registration, AR, bank, penalties)
--   2. An OPEN fiscal year (FY2026)
--   3. Default cost centers
--   4. Ledger accounts (per COA account x open fiscal year) so journal lines
--      and invoice lines have concrete ledger_account targets to reference.
--
-- Guards make every INSERT idempotent, so this file is safe to re-run against
-- a partially-seeded dev database (Flyway itself guarantees single application
-- per environment).
--
-- COA numbering follows the standard 4-digit scheme:
--   1xxx ASSET (DEBIT) | 2xxx LIABILITY (CREDIT) | 3xxx EQUITY (CREDIT)
--   4xxx REVENUE (CREDIT) | 5xxx EXPENSE (DEBIT)
-- ============================================================================

BEGIN;

-- ----------------------------------------------------------------------------
-- 1. Chart of Accounts
-- ----------------------------------------------------------------------------
INSERT INTO chart_of_accounts (account_number, account_name, account_type, normal_balance, description)
SELECT v.account_number, v.account_name, v.account_type, v.normal_balance, v.description
FROM (VALUES
    ('1100', 'Accounts Receivable',        'ASSET',    'DEBIT',  'Outstanding student fee receivables'),
    ('1200', 'Bank',                       'ASSET',    'DEBIT',  'Main operating bank account'),
    ('4100', 'Tuition Fees',               'REVENUE',  'CREDIT', 'Tuition fee revenue'),
    ('4200', 'Hostel Fees',                'REVENUE',  'CREDIT', 'Hostel accommodation revenue'),
    ('4300', 'Registration Fees',          'REVENUE',  'CREDIT', 'Registration fee revenue'),
    ('4600', 'Late Payment Penalties',     'REVENUE',  'CREDIT', 'Late payment penalty revenue')
) AS v(account_number, account_name, account_type, normal_balance, description)
WHERE NOT EXISTS (SELECT 1 FROM chart_of_accounts c WHERE c.account_number = v.account_number);

-- ----------------------------------------------------------------------------
-- 2. OPEN Fiscal Year
-- ----------------------------------------------------------------------------
INSERT INTO fiscal_year (year_name, start_date, end_date, status)
SELECT 'FY2026', DATE '2026-01-01', DATE '2026-12-31', 'OPEN'
WHERE NOT EXISTS (SELECT 1 FROM fiscal_year WHERE year_name = 'FY2026');

-- ----------------------------------------------------------------------------
-- 3. Default Cost Centers
-- ----------------------------------------------------------------------------
INSERT INTO cost_center (code, name, description)
SELECT v.code, v.name, v.description
FROM (VALUES
    ('MAIN',     'Main Campus',            'General institutional operations'),
    ('ACADEMIC', 'Academic Affairs',       'Teaching and academic departments'),
    ('HOSTEL',   'Hostel & Accommodation', 'Residential facilities'),
    ('ADMIN',    'Administration',         'Administrative services'),
    ('ICT',      'Information Technology', 'ICT infrastructure and services')
) AS v(code, name, description)
WHERE NOT EXISTS (SELECT 1 FROM cost_center c WHERE c.code = v.code);

-- ----------------------------------------------------------------------------
-- 4. Ledger Accounts — one per COA account x every OPEN fiscal year
--    (journal lines and invoice lines reference ledger_account, not COA).
-- ----------------------------------------------------------------------------
INSERT INTO ledger_account
    (account_number, account_name, account_type, normal_balance,
     opening_balance, current_balance, fiscal_year_id, parent_account_id, description)
SELECT c.account_number, c.account_name, c.account_type, c.normal_balance,
       0, 0, fy.id, c.id, c.description
FROM chart_of_accounts c
CROSS JOIN fiscal_year fy
WHERE fy.status = 'OPEN'
  AND NOT EXISTS (
      SELECT 1 FROM ledger_account la
      WHERE la.account_number = c.account_number AND la.fiscal_year_id = fy.id
  );

COMMIT;
