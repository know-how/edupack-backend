# Edupack ERP — PostgreSQL V1 Baseline Report

Date: 2026-08-13 · DB: PostgreSQL 18.4 (localhost:5433) · Baseline: `app/src/main/resources/db/migration/V1__baseline.sql`

---

## 1. PostgreSQL Baseline Summary

The **V1 schema baseline is generated, frozen, and validated end-to-end**:

1. Clean boot of the app against an empty PostgreSQL database (`ddl-auto: update` temporarily) produced the Hibernate-generated schema.
2. `pg_dump --schema-only --no-owner --no-privileges` captured it.
3. `scripts/generate_v1_baseline.py` normalized it into `V1__baseline.sql` — stripped the pg_dump/psql preamble (`SET`/`set_config` session lines, `\restrict`/`\unrestrict` meta-commands), removed the `flyway_schema_history` table/index (Flyway owns it), collapsed blank runs, added an immutable-file header.
4. Placeholder `V1__baseline_placeholder.sql` deleted (Flyway forbids two V1 files).
5. `ddl-auto` remains **`validate`** in all profiles.
6. **Validation boot succeeded**: Flyway applied V1 in 4.2s, Hibernate validated the schema, app started in 50s with **zero schema errors**, auth + full CRUD + auditing verified against the Flyway-managed schema.

## 2–7. Baseline Counts

| Metric | Count |
|---|---|
| Entities in code (`@Entity`) | 222 |
| **Tables in V1** | **160** |
| Foreign keys | 217 |
| Unique constraints | 91 |
| Indexes | 234 |
| Sequences | 136 |
| Check constraints | 57 |
| V1 file size | ~311 KB / ~10,300 lines |

**Entity → table gap (222 vs 160):** the missing 62 entities live in modules **excluded from `app/pom.xml`** — Billing (5), Financials (16), Receipting (4), VoucherManagement (4), ProcurementManagement (18), PaymentPlan, Notifications, etc. Their schemas land as **new V{n} migrations when those modules are enabled** — not part of V1, and correctly so: they are not on the app's runtime classpath.

## 8. Schema Improvement Report

### Findings from live-schema review

| # | Finding | Severity | Recommendation |
|---|---|---|---|
| 1 | **44 money columns are `double precision`** (payroll `net_pay`, `gross_earnings`, leave ledger `running_balance`/`credit`/`debit`, etc.) across 35 entities | **High** | Binary floating point cannot represent most decimal amounts exactly. Convert to `NUMERIC(19,4)` in the V2 financials migration (before any money tables hold real data). The `FINANCIAL_ARCHITECTURE.md` design already mandates this for the new GL. |
| 2 | **No partial indexes on `deleted`/`active`** — every read filters `deleted = false`, but soft-delete flags are plain columns | Medium | Add `CREATE INDEX … ON t (id) WHERE deleted = false` (or composite) for hot tables once query patterns are known. V2+ hardening. |
| 3 | **No `@PrePersist`-style user audit on 62 excluded-module entities** — fixed at `BaseEntity` level for all 160 runtime tables (verified: `createdBy`/`lastModifiedBy` populated) | — | Already resolved; listed for completeness. |
| 4 | **Orphan `_id` columns with no FK** — only 7, all benign: `national_id` (identity number, not a FK), `users.source_id` (documented polymorphic ref), `human_resource_engagement_survey_response.respondent_id` | Low | Leave as-is; do not invent FKs for non-relationships. |
| 5 | **`flyway_schema_history` index excluded from baseline** — correct (Flyway creates it) | — | Expected. |
| 6 | **No partitioning** on any table | Low (future) | Largest tables (`users`, `human_resource_employee`, receipts, journal entries) qualify later; design partition keys in V2+ when volumes justify it. |
| 7 | **Reserved-word table `user` → `users`** — fixed before baseline capture; all `references user` FKs now target `users` | — | Resolved; the baseline is correct. |

### Confirmed healthy

- All 217 FKs target existing tables (dependency-ordered by pg_dump); scratch-DB apply with `ON_ERROR_STOP=1` exit 0.
- 57 check constraints (Hibernate enum `check … in (…)`) created correctly.
- `boolean` defaults (`active=true`, `deleted=false`) correct — MySQL `TINYINT` artifacts gone.
- `bigserial` identity + `OWNED BY` sequences correct for all tables.

## 9. Flyway Validation Report

| Step | Result |
|---|---|
| Flyway validate (pre-migrate) | ✅ "Successfully validated 1 migration" |
| Flyway migrate | ✅ "Successfully applied 1 migration to schema public, now at version v1" (4.2s) |
| Hibernate `ddl-auto: validate` | ✅ No `Schema-validation` errors — entity mappings match V1 exactly |
| App startup | ✅ `Started EdupackApplication in 50.0s` |
| Auth | ✅ JWT issued (admin/Admin@123 after password reset — seeder's default hash is unknown) |
| CRUD on Flyway schema | ✅ Inventory product create/list/search; `createdBy`/`lastModifiedBy` = `admin` |

**Reproducibility note:** the first validation boot failed with "missing table [admission_academic_year]" — root cause was a **stale jar**: `mvn install` (without `clean`) had left the old `V1__baseline_placeholder.sql` inside `app/target/edupack.jar`, so Flyway applied `SELECT 1` instead of the schema. After `mvn clean install`, the jar contained only `V1__baseline.sql` and the boot succeeded. Lesson: **always `clean install` when migrations change.**

## 10. Production Readiness Report

| Module | Tables | FKs | Readiness notes |
|---|---|---|---|
| Admissions | 10 | 9 | ✅ Validated; FKs to users/employees |
| Curriculum | 9 | 10 | ✅ Validated |
| HR (incl. Leave Ledger) | 40+ | 60+ | ✅ Validated; **money columns in leave ledger/payroll are `double` — V2 fix** |
| Payroll | 12 | — | ⚠️ All money `double precision`; convert before go-live |
| Hostel | 12 | 9 | ✅ Validated |
| Library | 8 | 8 | ✅ Validated; FKs to `users` |
| Inventory | 6 | 3 | ✅ Validated; product CRUD tested end-to-end |
| Fees | 0 | — | ⚠️ Module present but no entities on app classpath (fees tables land with the billing build) |
| Receipting | 0 (excluded) | — | ⚠️ 4 entities excluded from `app/pom.xml`; tables in V2 when enabled |
| Financials | 0 (excluded) | — | ⚠️ 16 entities excluded; GL/billing tables in V2+ per `FINANCIAL_ARCHITECTURE.md` |
| User Management | 8 (`users`, `user_group`, `role`, `authority`, …) | 12 | ✅ Validated; `user` reserved-word fix included |
| Security | token, blacklist | 2 | ✅ Validated |

**Readiness verdict:** the 160-table baseline is production-shaped (FKs, unique, checks, audit, soft-delete, versioning all present). The two V2 blockers are both money-related: convert the 44 `double precision` money columns to `NUMERIC` and add partial indexes for the soft-delete hot path.

---

## POSTGRESQL BASELINE CREATED ✅

## READY FOR DATA MIGRATION?

**YES** — V1 is frozen, `ddl-auto: validate` passes, and the app boots + serves CRUD against the Flyway-managed schema. No production data exists today, so data migration is a reference-data load (roles/groups already seeded by the app's initializers; holiday definitions auto-seed).

## NEXT STEP

**Student Billing Development** — the higher-business-value path. Per `FINANCIAL_ARCHITECTURE.md`, billing/GL/Financials are greenfield and should be **built natively on PostgreSQL** (their tables land as V2+ migrations), which also resolves the `double`-money issue before any financial data is written. Reference-data migration is trivial (seeded by initializers) and can ride along.
