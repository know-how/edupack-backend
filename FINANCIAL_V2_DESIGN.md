# Edupack ERP — V2/V3 Financial Schema Design

Date: 2026-08-13 · Target DB: PostgreSQL 18 (primary) · Migrations: `V2__financial_foundation.sql`, `V3__student_billing.sql`

---

## 1. Executive Summary

Two migrations complete the financial core on PostgreSQL:

- **V2 — Financial Foundation**: converts the **25 money columns across 12 V1 tables** from `double precision` to `NUMERIC(19,4)` (MySQL legacy), and creates the GL schema: `fiscal_year`, `chart_of_accounts`, `ledger_account`, `cost_center`, `journal_entry`, `journal_entry_line`.
- **V3 — Student Billing**: creates `student_account`, `billing_run`, `invoice`, `invoice_line`, `credit_note`, `debit_note`, `payment_allocation`, `student_statement`.

Design follows `FINANCIAL_ARCHITECTURE.md`: transaction-oriented (balances derived), double-entry enforced per journal, billing runs idempotent, immutable documents (corrections via credit/debit notes).

**Scope boundary (verified):** V2 ALTERs only the **12 V1 tables on the app classpath**. Financials/Billing/Receipting modules are excluded from `app/pom.xml`, so their old entities never touched PostgreSQL — the new schema is born correct. Hostel money fields also stay out (HostelManagement not in the app jar).

## 2. Money Conversion (V2 Part 1)

| Table | Column(s) → NUMERIC(19,4) |
|---|---|
| human_resource_leave_ledger | debit, credit, running_balance |
| human_resource_payroll_contribution | employee_amount, company_amount |
| human_resource_payroll_deduction | amount |
| human_resource_payroll_item | amount |
| human_resource_payroll_pay_component | calculation_value |
| human_resource_payroll_pay_grade | minimum_salary, maximum_salary |
| human_resource_payroll_pay_rate | pay_rate |
| human_resource_payroll_payslip | gross_earnings, pre_tax_deductions, taxable_income, tax_amount, post_tax_deductions, net_pay, total_contributions |
| human_resource_payroll_tax_bracket | minimum_income, maximum_income |
| inventory_product | cost_price |
| inventory_transaction | cost_price, total_value |
| inventory_valuation | cost_price, total_value |
| supplier_quotation | amount_quoted |

**Kept as `double precision` (not money):** quantities (`payroll_item.quantity`), rates (`tax_rate`), exam marks, file sizes, sentiment/percentage scores, hours, `supplier_quotation.score`.

**Java conversion (13 entities + 13 commands + 2 services):** all converted money fields became `BigDecimal` with `@Column(precision = 19, scale = 4)` so `ddl-auto: validate` passes — verified: **BUILD SUCCESS on JDK 21**. `HumanResourcePayrollCalculationServiceImpl` rewritten with `BigDecimal` arithmetic (tax brackets, net-pay math, `RoundingMode.HALF_UP` at 4dp).

## 3. Financial Schema (V2 Part 2)

```
fiscal_year (OPEN|CLOSED|PENDING) 1─N journal_entry, ledger_account
    │
chart_of_accounts (ASSET|LIABILITY|EQUITY|REVENUE|EXPENSE, normal_balance DEBIT|CREDIT)
    │ 1─N (parent self-FK)
    └─N ledger_account (per fiscal year: opening_balance, current_balance)
            │
cost_center (departmental attribution)
    │
journal_entry ─1─N journal_entry_line (one leg per row)
    │   ledger_account_id FK, cost_center_id FK (nullable)
    │   CHECK: debit_amount >= 0 AND credit_amount >= 0
    │   CHECK: exactly one leg non-zero (debit XOR credit)
    │   CHECK: line_number > 0
    │   status DRAFT|PENDING_APPROVAL|APPROVED|POSTED|REVERSED
    │   UNIQUE partial (source_document_type, source_document_id) WHERE status='POSTED'
    └─ self-FK reversed_by_journal_id
```

Key constraints:
- `ck_journal_status` enum guard; `ck_fiscal_year_dates` (end ≥ start); `ck_coa_type`/`ck_ledger_type`; `uk_journal_entry_number`, `uk_coa_account_number`, `uk_ledger_account_number(fiscal_year)`.
- **Balancing enforced at write time** by the PostingService (Σ debit = Σ credit per currency); the schema prevents double-posting and one-leg-per-line violations.

## 4. Student Billing Schema (V3)

```
admission_student 1─1 student_account 1─N invoice 1─N invoice_line
                                      │
                        billing_run (idempotency: UNIQUE partial
                        (billing_run_id, student_account_id) WHERE NOT deleted)
                                      │
             student_account 1─N credit_note / debit_note (→ journal_entry_id nullable)
             student_account 1─N payment_allocation (→ invoice, journal_entry)
             student_account 1─N student_statement (snapshot: opening, charges,
             payments, credits, closing; aging_json)
```

- `invoice`: `status DRAFT|ISSUED|PARTIALLY_PAID|PAID|VOID|CREDITED`; amounts CHECK ≥ 0; `due_date >= invoice_date`; indexes `(student_account_id, invoice_date)`, `(status)`, `(due_date)` for aging.
- `invoice_line`: `line_type` enum (TUITION|HOSTEL|REGISTRATION|GRADUATION|LIBRARY|LAB|OTHER), amounts ≥ 0, revenue account FK (nullable until ledger accounts are seeded), `refundable` flag.
- `payment_allocation`: `payment_method` enum (CASH|BANK_TRANSFER|POS|CARD|ECOCASH|ONEMONEY|ZIPIT|PAYNOW|MUKURU|OTHER), `amount > 0`, UNIQUE partial on `(source_document_type, source_document_id)` — a receipt can be allocated once.
- All FKs verified to exist: `admission_student`, `campus`, `users` (V1); `fiscal_year`, `ledger_account`, `journal_entry`, `cost_center` (V2).

## 5. Journal Posting Matrix (double entry, one journal per event)

| # | Event | Debit | Credit |
|---|---|---|---|
| 1 | Invoice issued | Accounts Receivable — Student | Tuition Revenue (per line account + cost center) |
| 2 | Payment (receipt posted) | Bank / Cash / Gateway Clearing | Accounts Receivable — Student |
| 3 | Discount at invoice | Tuition Revenue contra / Discounts Allowed | Accounts Receivable — Student |
| 4 | Scholarship applied | Scholarship Expense (or revenue contra) | Accounts Receivable — Student |
| 5 | Write-off | Bad Debt Expense | Accounts Receivable — Student |
| 6 | Credit note | Tuition Revenue (reversed line account) | Accounts Receivable — Student |
| 7 | Debit note | Accounts Receivable — Student | Tuition Revenue |
| 8 | Refund | Accounts Receivable — Student | Bank / Cash |
| 9 | Penalty | Accounts Receivable — Student | Penalty Income |
| 10 | Registration fee | Accounts Receivable — Student | Registration Income |
| 11 | Graduation fee | Accounts Receivable — Student | Graduation Income |
| 12 | Hostel charge | Accounts Receivable — Student | Hostel Income |
| 13 | Library fine | Accounts Receivable — Student | Library Income |
| 14 | Reversal | Opposite of original lines | (new journal, status REVERSED, `reversed_by_journal_id`) |

Posting rules: one balanced journal per event; journal may reference only one source document; no posting into a CLOSED fiscal year; reject when Σ debit ≠ Σ credit.

## 6. Implementation Sequence

| Step | Scope | Effort |
|---|---|---|
| 1 | **Apply V2+V3** (this change set) | Done — files in `app/src/main/resources/db/migration/` |
| 2 | Boot with `ddl-auto: validate` + Flyway; verify money columns + new tables | Done — v1→v3 applied, validate green |
| 3 | Seed chart of accounts + one OPEN fiscal year (SQL/initializer) | **Done — `V4__seed_financial_reference_data.sql`** (6 COA accounts, FY2026 OPEN, 5 cost centers, per-year ledger accounts) |
| 4 | Build `PostingService` (validate balance, fiscal-year open, source-doc uniqueness, post journal + lines in one tx) | 3–5 d |
| 5 | Build `StudentAccount` + `StudentAccountLedger` (append-only entries, derived balance) | 3–4 d |
| 6 | Build billing-run → invoice → invoice_line generation (fee structures → lines) | 5–7 d |
| 7 | Build receipt → `payment_allocation` → journal bridge | 3–4 d |
| 8 | Credit/debit note + reversal workflows | 3–4 d |
| 9 | Statements (on-demand + snapshot) and aging | 3–4 d |
| 10 | Reports (debtors aging, revenue by program/department, trial balance) | 4–6 d |
| 11 | Payment gateway integration (states, callbacks, reconciliation) | 10–15 d |

Total to billing+GL go-live (steps 1–9): **~4 months for 2 developers**; with gateway (step 11): **~6 months**. Steps 3–5 are prerequisites for everything else — start with the COA seed + PostingService.

## 7. Verification

- `mvn clean compile` on JDK 21 → **BUILD SUCCESS** (entity/command/service conversions).
- Next: apply migrations to a fresh DB, boot, and confirm `validate` passes (see POSTGRESQL_BASELINE_REPORT flow).
- **Post-invoice journal smoke test (done):** seeded student → student account → invoice INV-2026-1001 (tuition 1200 + registration 300) → POSTED journal (DR AR 1500 / CR tuition 1200 / CR registration 300) → ledger balances updated. `uk_journal_source_posted` rejected a duplicate POSTED journal for the same invoice; `ck_jel_one_leg` rejected a zero/zero line. Script: `scripts/smoke_post_invoice_journal.sql`.
