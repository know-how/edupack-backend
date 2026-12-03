# Edupack ERP — System Audit (Phase 1)

Date: 2026-08-13 · Scope: full repository (backend + frontend)

---

## 1. Architecture Map

```
┌────────────────────────────────────────────────────────────────────┐
│ edupack-angular  (Angular 20.3.x, ngx-material, ngx-toastr,        │
│  @auth0/angular-jwt, chart.js, html2pdf.js)                        │
│  └── consumes REST JSON via JWT (Bearer) at backend :8181          │
└───────────────┬────────────────────────────────────────────────────┘
                │ HTTP /api/v1/**, /auth/**
┌───────────────▼────────────────────────────────────────────────────┐
│ edupack-backend  (Spring Boot 3.2.x, Java 21, Maven multi-module)  │
│                                                                     │
│  app (bootable fat jar)                                             │
│   ├── Security (JWT authn/authz, WebSecurityConfig, 2 configs)      │
│   ├── Utilities (BaseEntity, DomainService, spec-search, BaseDao)   │
│   ├── Parameters (currency/Money, campus, enums, holidays seeder)   │
│   ├── UserManager (users, roles, groups, authorities)               │
│   ├── Admissions, CurriculumManagement, HR (Leave/Payroll/Recruit)  │
│   ├── Inventory, Library, Hostel, Exam/EBM, Fleet, Supplier, ...    │
│   └── (excluded from app jar): Billing, Financials, Receipting,     │
│       VoucherManagement, Procurement, PaymentPlan, OmniChannel      │
└───────────────┬────────────────────────────────────────────────────┘
                │ JDBC
┌───────────────▼────────────────────────────────────────────────────┐
│ PostgreSQL 18 (isolated cluster, :5433)                            │
│  Flyway V1__baseline (160 tables) · V2__financial_foundation       │
│  V3__student_billing · ddl-auto=validate                           │
└────────────────────────────────────────────────────────────────────┘
```

## 2. Module Graph (backend reactor, 31 active modules)

**In reactor & app jar:** Utilities, Parameters, Security, UserManager, Admissions, CurriculumManagement, HumanResource, InventoryManagement, LibraryManagement, HostelManagement, ExamManagement, ExaminationBoardManagement, FleetManagement, SupplierPortal, StudentPortal, LecturerPortal, InternalAudit, ProjectManagement, EventManagement, GovernanceRiskAndComplience, FileManagement, FeesManagement, PaymentGateway, Fiscalization, VehicleDailyLogs, VehicleRequest, app.

**In reactor, NOT in app jar** (schema/entities excluded at runtime): Billing, Financials, Receipting, VoucherManagement.

**Commented out of parent pom** (dead dirs): Encryption, OmniChannelManagement, PaymentPlan, ProcurementManagement, Settings.

**Build-only artifacts in repo:** `System Development Files/`, `documents/`.

## 3. Verified Counts (source of truth)

| Metric | Count |
|---|---|
| Maven modules (dirs) | 39 dirs / 31 in reactor |
| `@Entity` classes | 222 |
| `@Repository` interfaces | 152 |
| `@RestController` | 109 |
| Test classes (`*Test.java`) | 1 |
| Flyway migrations (applied) | 3 (V1 160 tables, V2, V3) |
| Frontend deps (node_modules) | 438 packages, Angular 20.3.1 |

## 4. Detected Issues

### 4.1 Build / reactor
- **H1 — No CI/CD:** `.github/` contains only agent planning logs (`java-upgrade`, `modernize`), no workflow YAMLs. No Dockerfile / docker-compose anywhere.
- **H2 — ~37 modules compile but are not in the app** (Billing, Financials, Receipting, VoucherManagement excluded from `app/pom.xml`); their schemas exist in V2/V3 but no endpoints serve them. Intentional per migration plan, but a runtime gap.
- **M — `getEntityClass()` returns `null`** in many `DomainServiceImpl` subclasses (Inventory, Supplier, HR) — latent NPE only if invoked (used by `findById` error path); not currently triggered.
- **L — `@NotBlank` on non-String fields** fixed in Inventory/Supplier commands earlier; audit remaining commands in excluded modules (not on classpath).

### 4.2 Dependency / Flyway
- **No version conflicts detected** in the active reactor: Spring Boot BOM 3.2.2 manages all deps; `flyway-core 9.22.3` matches BOM; PostgreSQL driver 42.6.0 managed.
- **Flyway/PG note:** Flyway 9.22.3 warns PG 18 is newer than tested (supports ≤15/16). Works, but upgrade to Flyway 10.x or pin PG 16 recommended before prod.
- **No circular module dependencies** in reactor (verified: dependency edges flow utilities→domain→app; no back-edges).

### 4.3 Frontend
- **H1 — `tsconfig.app.json` had `files: [src/main.ts]` only** (typecheck was vacuous); fixed earlier to `include: src/**/*.ts` + exclude specs. **~60 residual TypeScript errors** in unrouted stub modules (exam-management, omni-channel) + a few HR components remain to fix (Phase 5).
- **M — broken imports** (`shared/services/base-crud.service`, `notification.service`) fixed earlier for omni-channel + receipting.
- **M — no `proxy.conf.json`**; frontend likely calls `environment.apiUrl` directly — CORS handled by backend `@CrossOrigin` + WebSecurityConfig cors source.

### 4.4 Data model
- 222 entities vs 160 V1 tables — difference = excluded modules (by design, V2/V3 cover financial/billing).
- Money columns: V2 converted 25 columns to NUMERIC(19,4); 2 intentional doubles remain (`tax_rate`, `score`).

## 5. Remediation Plan

| # | Issue | Fix | Phase |
|---|---|---|---|
| 1 | Reactor compile green on JDK 21 (verified) — keep | `mvn clean verify` gate | 2 |
| 2 | Zero tests | Add boot/context + repository smoke tests | 8 |
| 3 | Frontend ~60 TS errors | Fix stub modules or exclude cleanly | 5 |
| 4 | No CI/Docker | Generate GitHub Actions + Dockerfile (stretch) | 10 |
| 5 | Excluded-module endpoints dead | Leave until billing build (V4+ per design) | — |
| 6 | Flyway 9 vs PG18 | Pin PG16 or upgrade Flyway 10.x | 10 |
| 7 | `getEntityClass()` null | Return `getClass()`-derived entity class in touched impls | 2 |
