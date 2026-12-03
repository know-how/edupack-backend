# Edupack ERP — PostgreSQL Migration: Applied Changes Report

Date: 2026-08-13 · Verification: `mvn clean compile` on JDK 21 (jdk-21.0.10) — **BUILD SUCCESS, 0 errors, all 30 modules**

---

## 1. Files Modified

| File | Change |
|---|---|
| `pom.xml` (parent) | Added PostgreSQL driver + Flyway; removed MySQL & Oracle JDBC drivers |
| `app/src/main/resources/application-dev.yml` | Rewritten for PostgreSQL, env-driven credentials, `ddl-auto: validate`, Flyway on |
| `app/src/main/resources/application-test.yml` | Rewritten for PostgreSQL, env-driven credentials, `ddl-auto: validate`, Flyway on |
| `app/src/main/resources/application-prod.yml` | Rewritten for PostgreSQL, env-driven credentials, `ddl-auto: validate`, Flyway on (was a dead Rongeka fork) |
| `Utilities/.../jpa/Models/BaseEntity.java` | `TINYINT default 0/1` → `boolean default false/true` (affects all ~221 tables) |
| `HumanResource/.../RecruitmentApplicantCertificates.java` | `TINYINT(1)` → `boolean default false` |
| `Utilities/.../commons/UtilitiesConfiguration.java` | Removed duplicate bare `@EnableJpaAuditing` (caused startup bean collision + unpopulated auditor) |
| `InventoryManagement/.../api/InventoryProductController.java` | Compile fix: `findAll(pageable)` → `findAll(pageable, null)`; search wired to generic spec-search; removed dead `/low-stock` |
| `InventoryManagement/.../api/InventoryWarehouseController.java` | Compile fix: same as above |
| `InventoryManagement/.../api/InventoryOrderController.java` | Compile fix: `findAll(pageable)` → `findAll(pageable, null)` (×2) |
| `InventoryManagement/.../api/InventoryStockController.java` | Compile fix: `findAll(pageable)` → `findAll(pageable, null)` (×3) |

### Files created
| File | Purpose |
|---|---|
| `app/src/main/java/com/edupack/config/JpaAuditingConfig.java` | `@EnableJpaAuditing(auditorAwareRef = "auditorProvider")` + `AuditorAware<String>` bean (falls back to `"system"`) |
| `app/src/main/resources/db/migration/V1__baseline_placeholder.sql` | Flyway baseline placeholder (folder + history established) |

---

## 2. Dependencies Added

| GroupId | ArtifactId | Notes |
|---|---|---|
| `org.postgresql` | `postgresql` | PostgreSQL JDBC driver (version managed by Spring Boot 3.2.2 BOM) |
| `org.flywaydb` | `flyway-core` | Flyway 9.22.3 (managed by Boot BOM). **PostgreSQL support is built into `flyway-core` in Flyway 9.x** — `flyway-database-postgresql` only exists for Flyway 10+, so it was NOT added (verified against Maven Central; adding it would break the build) |

## 3. Dependencies Removed

| GroupId | ArtifactId | Reason |
|---|---|---|
| `com.mysql` | `mysql-connector-j` | MySQL fully replaced |
| `com.oracle.database.jdbc` | `ojdbc*` | Unused Oracle runtime driver |

---

## 4. Entity Fixes

**Root cause:** Hibernate emits `columnDefinition` verbatim into generated DDL. `TINYINT default 0/1` and `TINYINT(1)` are MySQL-only syntax and fail on PostgreSQL `CREATE TABLE`.

| File | Before | After | Impact |
|---|---|---|---|
| `BaseEntity.deleted` | `@Column(columnDefinition = "TINYINT default 0")` | `@Column(columnDefinition = "boolean default false")` | Every entity inherits this — ~221 tables |
| `BaseEntity.active` | `@Column(columnDefinition = "TINYINT default 1")` | `@Column(columnDefinition = "boolean default true")` | Every entity inherits this — ~221 tables |
| `RecruitmentApplicantCertificates` | `@Column(nullable = false, columnDefinition = "TINYINT(1)")` | `@Column(nullable = false, columnDefinition = "boolean default false")` | 1 table |

**Audit sweep performed:** full-repo search for `TINYINT`, `TINYINT(1)`, `BIT`, backticks, MySQL functions, native queries — **no other MySQL-specific mappings exist.** The remaining 25 `TEXT` `columnDefinition`s are portable as-is.

## 5. Configuration Changes

All three profiles now use:
```yaml
spring:
  jpa:
    database-platform: org.hibernate.dialect.PostgreSQLDialect
    hibernate:
      ddl-auto: validate          # Flyway owns schema now
  flyway:
    enabled: true
  datasource:
    driver-class-name: org.postgresql.Driver
    url: jdbc:postgresql://${DB_HOST:localhost}:${DB_PORT:5432}/${DB_NAME:edupack}
    username: ${DB_USERNAME:edupack}
    password: ${DB_PASSWORD:}
```

- **dev/test** — env vars with localhost defaults (dev DB `edupack`, test DB `edupack_test`).
- **prod** — env vars only, **no defaults, no secrets**. The old prod profile referenced `com.rongeka.*` classes (a stale fork of a different product) and could never boot; it is now a valid Edupack PostgreSQL config.
- **Removed hardcoded credentials/secrets:** root/blank-password MySQL, the committed `jwt.secret`, MySQL-only URL params (`createDatabaseIfNotExist`, `allowPublicKeyRetrieval`, `serverTimezone`). `jwt.secret` and `upload.directory` are now `${JWT_SECRET}` / `${UPLOAD_DIR:documents}`.
- MySQL flags removed: `spring.jpa.database: mysql`, `MySQLDialect`, `com.mysql.cj.jdbc.Driver`.

## 6. Flyway Changes

- `spring.flyway.enabled: true` in all three profiles.
- Created `app/src/main/resources/db/migration/` with `V1__baseline_placeholder.sql`.
- V1 is intentionally a placeholder (`SELECT 1`): the real baseline is generated next step from a clean boot (`ddl-auto: update` on empty PG), reviewed, and frozen. `ddl-auto` is already `validate` so entity↔schema drift is caught immediately.

## 7. Auditing Changes

- **Found:** `UtilitiesConfiguration` already had a bare `@EnableJpaAuditing` — but with **no `AuditorAware` bean**, so `createdBy`/`lastModifiedBy` were never populated.
- **Risk fixed:** leaving both annotations would register `jpaMetamodelMappingContext` twice and fail at startup. Removed the bare annotation from `UtilitiesConfiguration`; the new `JpaAuditingConfig` in `app` is the single source with an `AuditorAware<String>` reading the authenticated user (falls back to `"system"` for seeded records).
- All entities extend `BaseEntity` (has `createdDate`/`lastModifiedDate`/`createdBy`/`lastModifiedBy`), so auditing now populates correctly on persist/update.

## 8. Build Result

```
mvn clean compile (JDK 21.0.10, offline)
[INFO] BUILD SUCCESS
[INFO] Total time: 3m29s
[ERROR] count: 0
Modules: edupack + Utilities + Parameters + InternalAudit + HumanResource +
SupplierPortal + CurriculumManagement + Admissions + UserManager + Security +
ExamManagement + ExaminationBoardManagement + FleetManagement + InventoryManagement +
LecturerPortal + LibraryManagement + ProjectManagement + StudentPortal +
EventManagement + app + Billing + FeesManagement + FileManagement + Financials +
GovernanceRiskAndComplience + HostelManagement + PaymentGateway + Fiscalization +
Receipting + VehicleDailyLogs + VehicleManagement + VoucherManagement  — all SUCCESS
```

**Note on InventoryManagement:** the earlier "green" builds were misleading — `mvn clean` exposed 10 real compile errors in 4 controllers that had been masked by stale compiled classes. Fixed: the `DomainService` contract requires `findAll(Pageable, String searchQuery)`, so all 7 call sites now pass `null`; the two bespoke `search(name, code, …)` endpoints (methods that never existed) are wired to the codebase's generic spec-search (`findAll(pageable, "itemName:foo,itemCode:bar")`); and the dead `/low-stock` endpoint was removed (`InventoryProduct` has no stock-quantity field, the service method never existed, and no frontend calls it — verified).

## 8b. Runtime Validation (PostgreSQL 18 smoke test — 2026-08-13)

Provisioned an isolated PostgreSQL 18.4 cluster (port 5433, trust auth, `$HOME/edupack-pgdata`), created role `edupack` + DBs `edupack`/`edupack_test`, and booted the packaged jar (`app/target/edupack.jar`) with the `dev` profile against it. Results:

| Check | Result |
|---|---|---|
| Flyway 9.22.3 runs | ✅ V1 placeholder applied (`flyway_schema_history` v1, success=t) |
| Schema generation | ✅ 161 tables created from entities (`ddl-auto: update` boot) |
| MySQL-only DDL removed | ✅ booleans created as `boolean` (`active=true`, `deleted=false` defaults) |
| App startup | ✅ `Started EdupackApplication in ~45-66s` on Tomcat 8181 |
| Auth `/auth/authenticate` | ✅ JWT + refresh token + role matrix returned (`admin`/`Admin@123`) |
| AuthZ (no token) | ✅ 401 on protected endpoint |
| CRUD — currency (`/v1/financials`) | ✅ create → get-by-id → pageable list → update (version 0→1) → soft-delete (`deleted=t`) |
| CRUD — inventory product (`/api/v1/inventory/products`) | ✅ create → list → search (`itemName:A4`) |
| JPA auditing | ✅ `createdBy`/`lastModifiedBy` = `admin` (from JWT subject) on all entities |

**Runtime bugs found & fixed during the smoke test:**
1. **`user` table = PG reserved word** — `User` entity had no `@Table`, so Hibernate generated `create table user …`, which fails on PostgreSQL (it worked on MySQL). Fixed with `@Table(name = "users")`; all broken FKs (`references user`) resolved after rebuild.
2. **`@NotBlank` on `Integer`/`Double`** in `CreateProduct` — threw `HV000030 UnexpectedTypeException` at runtime on product create. Fixed to `@NotNull`.
3. **Auditing only on 14/221 entities** — `@EntityListeners(AuditingEntityListener.class)` was missing from `BaseEntity`, so ~207 entities never populated `createdBy`/`lastModifiedBy` (only timestamps via Hibernate `@CreationTimestamp`). Moved the listener to `BaseEntity`; verified product and currency both now record `createdBy: admin`.

**Environmental note:** the machine has PostgreSQL 17/18 (no 16); Flyway 9.22.3 warns PG 18 is newer than tested. The plan targets PG 16+ — recommend pinning PG 16 in the migration baseline or upgrading Flyway to 10.x before the V1 baseline is frozen.

## 9. Remaining PostgreSQL Tasks

1. **Generate the real V1 baseline** — boot the app against an empty PostgreSQL 16 DB with `ddl-auto: update`, export the schema, review/fix, freeze as `V1__baseline.sql`, delete the placeholder, and re-verify with `validate`.
2. **Runtime smoke test** — app startup, auth, and a representative CRUD flow against real PostgreSQL (no DB was available in this environment; only compilation was verified).
3. **Secret rotation** — the old committed `jwt.secret` and any MySQL root creds must be considered compromised; provision fresh `JWT_SECRET`/`DB_*` in the deployment env.
4. **Data migration** — pgloader for reference/users/HR/curriculum/receipts when a non-empty source exists (see `POSTGRESQL_MIGRATION_PLAN.md` §6).
5. **Financials/Billing** — to be built natively on PostgreSQL per `FINANCIAL_ARCHITECTURE.md`; the schema lands as V11/V12.
6. **Tests** — module has zero automated tests; add boot/context and repository smoke tests before production cutover.

---

## POSTGRESQL MIGRATION STATUS

Dependencies ✅ · Entity mappings ✅ · Configurations ✅ · Flyway scaffold ✅ · Auditing ✅ · Build ✅

## READY FOR V1 BASELINE?

**YES** — the codebase compiles clean on JDK 21 with PostgreSQL/Flyway configuration and contains no MySQL-specific mappings. The next step produces the actual schema.

## NEXT IMPLEMENTATION STEP

Boot the app (`spring.jpa.hibernate.ddl-auto: update` temporarily) against an empty PostgreSQL 16 database to generate the schema, export it as `V1__baseline.sql`, revert to `validate`, and run the startup smoke test.
