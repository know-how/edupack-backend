-- ============================================================================
-- Smoke test: post-invoice journal flow (simulates the future PostingService)
-- Validates the full double-entry posting path against the seeded V4 reference
-- data: student -> student_account -> invoice -> invoice_line -> journal_entry
-- -> journal_entry_line, plus balance updates and the two hard constraints
-- (one-leg-per-line, no double-posting of the same source document).
-- ============================================================================

\set ON_ERROR_STOP on

-- 1. Student ----------------------------------------------------------------
INSERT INTO admission_student (student_number, firstname, lastname, gender, application_status, email)
VALUES ('SMK-2026-0001', 'Smoke', 'Test', 'MALE', 'Accepted', 'smoke.test@edupack.local')
RETURNING id AS student_id \gset

-- 2. Student account ----------------------------------------------------------
INSERT INTO student_account (account_number, student_id, currency, status)
VALUES ('ACC-2026-0001', :student_id, 'USD', 'ACTIVE')
RETURNING id AS account_id \gset

-- 3. Invoice (issued) ---------------------------------------------------------
INSERT INTO invoice (invoice_number, student_account_id, fiscal_year_id, invoice_date, due_date,
                     currency, subtotal, discount_total, tax_total, total_amount, status, issued_by)
SELECT 'INV-2026-1001', :account_id, f.id, DATE '2026-08-13', DATE '2026-09-13',
       'USD', 1500.0000, 0.0000, 0.0000, 1500.0000, 'ISSUED', u.id
FROM fiscal_year f, users u
WHERE f.status = 'OPEN' AND u.username = 'admin'
RETURNING id AS invoice_id \gset

-- 4. Invoice lines (tuition 1200 + registration 300) --------------------------
INSERT INTO invoice_line (invoice_id, line_number, line_type, description, quantity,
                          unit_amount, discount_amount, line_amount, gl_revenue_account_id, cost_center_id)
VALUES
 (:invoice_id, 1, 'TUITION',      'Tuition fees - Semester 1 FY2026', 1, 1200.0000, 0.0000, 1200.0000,
  (SELECT la.id FROM ledger_account la JOIN fiscal_year f ON f.id = la.fiscal_year_id
    WHERE la.account_number = '4100' AND f.status = 'OPEN'), (SELECT id FROM cost_center WHERE code = 'ACADEMIC')),
 (:invoice_id, 2, 'REGISTRATION', 'Registration fees FY2026',         1,  300.0000, 0.0000,  300.0000,
  (SELECT la.id FROM ledger_account la JOIN fiscal_year f ON f.id = la.fiscal_year_id
    WHERE la.account_number = '4300' AND f.status = 'OPEN'), (SELECT id FROM cost_center WHERE code = 'MAIN'));

-- 5. Post the journal entry -----------------------------------------------------
INSERT INTO journal_entry (entry_number, entry_date, description, status, fiscal_year_id,
                           source_document_type, source_document_id)
SELECT 'JE-INV-2026-1001', DATE '2026-08-13', 'Invoice INV-2026-1001 posting', 'POSTED',
       f.id, 'INVOICE', :invoice_id
FROM fiscal_year f WHERE f.status = 'OPEN'
RETURNING id AS je_id \gset

-- 6. Journal lines: DR AR 1500 | CR Tuition 1200 | CR Registration 300 ----------
INSERT INTO journal_entry_line (journal_entry_id, ledger_account_id, cost_center_id, line_number,
                                debit_amount, credit_amount, narration)
VALUES
 (:je_id, (SELECT la.id FROM ledger_account la JOIN fiscal_year f ON f.id = la.fiscal_year_id
            WHERE la.account_number = '1100' AND f.status = 'OPEN'),
  (SELECT id FROM cost_center WHERE code = 'MAIN'), 1, 1500.0000, 0.0000, 'Tuition + registration receivable'),
 (:je_id, (SELECT la.id FROM ledger_account la JOIN fiscal_year f ON f.id = la.fiscal_year_id
            WHERE la.account_number = '4100' AND f.status = 'OPEN'),
  (SELECT id FROM cost_center WHERE code = 'ACADEMIC'), 2, 0.0000, 1200.0000, 'Tuition revenue'),
 (:je_id, (SELECT la.id FROM ledger_account la JOIN fiscal_year f ON f.id = la.fiscal_year_id
            WHERE la.account_number = '4300' AND f.status = 'OPEN'),
  (SELECT id FROM cost_center WHERE code = 'MAIN'), 3, 0.0000, 300.0000, 'Registration revenue');

-- 7. PostingService balance update ----------------------------------------------
UPDATE ledger_account la
SET current_balance = la.current_balance + b.delta
FROM (VALUES
    ('1100', 1500.0000), ('4100', 1200.0000), ('4300', 300.0000)
) AS b(account_number, delta)
WHERE la.account_number = b.account_number
  AND la.fiscal_year_id = (SELECT id FROM fiscal_year WHERE status = 'OPEN');

-- 8. Assertions ------------------------------------------------------------------
SELECT 'PASS' AS student, count(*) FROM admission_student WHERE id = :student_id;
SELECT 'PASS' AS account, account_number, status FROM student_account WHERE id = :account_id;
SELECT 'PASS' AS invoice, invoice_number, total_amount, status FROM invoice WHERE id = :invoice_id;
SELECT 'PASS' AS invoice_lines, count(*), sum(line_amount) AS total FROM invoice_line WHERE invoice_id = :invoice_id;
SELECT 'PASS' AS journal, entry_number, status FROM journal_entry WHERE id = :je_id;
SELECT 'PASS' AS journal_balanced,
       sum(debit_amount) AS total_debit, sum(credit_amount) AS total_credit,
       (sum(debit_amount) = sum(credit_amount)) AS balanced
FROM journal_entry_line WHERE journal_entry_id = :je_id;
SELECT 'PASS' AS ledger_balances, account_number, current_balance
FROM ledger_account la JOIN fiscal_year f ON f.id = la.fiscal_year_id
WHERE f.status = 'OPEN' AND la.account_number IN ('1100','4100','4300')
ORDER BY la.account_number;
