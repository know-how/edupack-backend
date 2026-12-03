-- ============================================================================
-- V5__backfill_optimistic_lock_versions.sql
-- Edupack ERP — optimistic-lock version backfill
--
-- Rows inserted through raw SQL (V4 reference-data seed and manual test data)
-- leave the `version` column NULL because the DDL has no DEFAULT. Hibernate's
-- @Version optimistic locking NPEs ("current" is null) when such a row is
-- updated. JPA-inserted rows (initializers, services) always get version = 0
-- automatically, so only SQL-seeded rows need this fix.
--
-- Safe on every environment: a no-op for rows that already carry a version.
-- ============================================================================

BEGIN;

-- V4-seeded reference data
UPDATE chart_of_accounts SET version = 0 WHERE version IS NULL;
UPDATE fiscal_year        SET version = 0 WHERE version IS NULL;
UPDATE cost_center        SET version = 0 WHERE version IS NULL;
UPDATE ledger_account     SET version = 0 WHERE version IS NULL;

-- V3 billing tables (and SQL-seeded smoke-test rows)
UPDATE student_account    SET version = 0 WHERE version IS NULL;
UPDATE billing_run        SET version = 0 WHERE version IS NULL;
UPDATE invoice            SET version = 0 WHERE version IS NULL;
UPDATE invoice_line       SET version = 0 WHERE version IS NULL;
UPDATE credit_note        SET version = 0 WHERE version IS NULL;
UPDATE debit_note         SET version = 0 WHERE version IS NULL;
UPDATE payment_allocation SET version = 0 WHERE version IS NULL;
UPDATE student_statement  SET version = 0 WHERE version IS NULL;

-- V2 journal tables (SQL-seeded smoke-test rows)
UPDATE journal_entry      SET version = 0 WHERE version IS NULL;
UPDATE journal_entry_line SET version = 0 WHERE version IS NULL;

-- SQL-seeded smoke-test student
UPDATE admission_student  SET version = 0 WHERE version IS NULL;

COMMIT;
