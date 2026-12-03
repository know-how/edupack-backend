-- ============================================================================
-- Edupack ERP - V8: Fleet Management
-- ============================================================================
-- Fleet vertical slice (Vehicle -> VehicleRequest workflow -> VehicleDailyLog).
-- Corresponding entities live in the FleetManagement module:
--   com.edupack.fleetmanagement.Model.{Vehicle, VehicleRequest, VehicleDailyLog}
--
-- Workflow (enforced by CHECK constraints + service state machine):
--   REQUESTED -> APPROVED -> ASSIGNED -> COMPLETED
--   REQUESTED / APPROVED -> CANCELLED
--   REQUESTED -> REJECTED
--
-- Rules:
--   * NEVER edit this file once applied.
--   * ddl-auto=validate requires these column names/types to match the entities.
-- ============================================================================

-- ---------------------------------------------------------------------------
-- Vehicle master data
-- ---------------------------------------------------------------------------
CREATE TABLE vehicle (
    id                  BIGSERIAL PRIMARY KEY,
    active              BOOLEAN NOT NULL DEFAULT true,
    deleted             BOOLEAN NOT NULL DEFAULT false,
    version             INTEGER,
    created_by          VARCHAR(255),
    created_date        TIMESTAMP(6),
    last_modified_by    VARCHAR(255),
    last_modified_date  TIMESTAMP(6),
    registration_number VARCHAR(30)  NOT NULL,
    make                VARCHAR(60)  NOT NULL,
    model               VARCHAR(60)  NOT NULL,
    model_year          INTEGER,
    color               VARCHAR(30),
    vehicle_type        VARCHAR(20)  NOT NULL DEFAULT 'SEDAN',
    fuel_type           VARCHAR(20)  NOT NULL DEFAULT 'PETROL',
    capacity            INTEGER,
    current_mileage     DOUBLE PRECISION,
    insurance_expiry    DATE,
    license_expiry      DATE,
    status              VARCHAR(20)  NOT NULL DEFAULT 'AVAILABLE',
    assigned_driver     VARCHAR(120),
    notes               VARCHAR(500),
    CONSTRAINT uk_vehicle_registration UNIQUE (registration_number),
    CONSTRAINT ck_vehicle_type CHECK (vehicle_type IN ('SEDAN', 'SUV', 'VAN', 'MINIBUS', 'BUS', 'TRUCK', 'PICKUP')),
    CONSTRAINT ck_vehicle_fuel CHECK (fuel_type IN ('PETROL', 'DIESEL', 'ELECTRIC', 'HYBRID')),
    CONSTRAINT ck_vehicle_status CHECK (status IN ('AVAILABLE', 'IN_USE', 'MAINTENANCE', 'RETIRED'))
);

CREATE INDEX idx_vehicle_status ON vehicle (status);
CREATE INDEX idx_vehicle_type ON vehicle (vehicle_type);

-- ---------------------------------------------------------------------------
-- Vehicle requisition workflow
-- ---------------------------------------------------------------------------
CREATE TABLE vehicle_request (
    id                  BIGSERIAL PRIMARY KEY,
    active              BOOLEAN NOT NULL DEFAULT true,
    deleted             BOOLEAN NOT NULL DEFAULT false,
    version             INTEGER,
    created_by          VARCHAR(255),
    created_date        TIMESTAMP(6),
    last_modified_by    VARCHAR(255),
    last_modified_date  TIMESTAMP(6),
    request_reference   VARCHAR(30)  NOT NULL,
    requested_by        VARCHAR(120) NOT NULL,
    department          VARCHAR(120),
    purpose             VARCHAR(500) NOT NULL,
    destination         VARCHAR(120),
    passenger_count     INTEGER,
    date_needed         DATE,
    return_date         DATE,
    status              VARCHAR(20)  NOT NULL DEFAULT 'REQUESTED',
    vehicle_id          BIGINT,
    driver_name         VARCHAR(120),
    approved_by         VARCHAR(120),
    approval_date       DATE,
    approval_comment    VARCHAR(500),
    trip_start_odometer DOUBLE PRECISION,
    trip_end_odometer   DOUBLE PRECISION,
    CONSTRAINT uk_vehicle_request_reference UNIQUE (request_reference),
    CONSTRAINT ck_request_status CHECK (status IN ('REQUESTED', 'APPROVED', 'REJECTED', 'ASSIGNED', 'COMPLETED', 'CANCELLED')),
    CONSTRAINT ck_request_dates CHECK (return_date IS NULL OR date_needed IS NULL OR return_date >= date_needed),
    CONSTRAINT fk_request_vehicle FOREIGN KEY (vehicle_id) REFERENCES vehicle (id)
);

CREATE INDEX idx_request_status ON vehicle_request (status);
CREATE INDEX idx_request_vehicle ON vehicle_request (vehicle_id);
CREATE INDEX idx_request_date_needed ON vehicle_request (date_needed);

-- ---------------------------------------------------------------------------
-- Daily trip / fuel / maintenance logs
-- ---------------------------------------------------------------------------
CREATE TABLE vehicle_daily_log (
    id                  BIGSERIAL PRIMARY KEY,
    active              BOOLEAN NOT NULL DEFAULT true,
    deleted             BOOLEAN NOT NULL DEFAULT false,
    version             INTEGER,
    created_by          VARCHAR(255),
    created_date        TIMESTAMP(6),
    last_modified_by    VARCHAR(255),
    last_modified_date  TIMESTAMP(6),
    log_date            DATE           NOT NULL,
    vehicle_id          BIGINT         NOT NULL,
    driver_name         VARCHAR(120),
    start_odometer      DOUBLE PRECISION,
    end_odometer        DOUBLE PRECISION,
    distance_travelled  DOUBLE PRECISION,
    fuel_litres         DOUBLE PRECISION,
    fuel_cost           NUMERIC(19,4),
    maintenance_notes   VARCHAR(500),
    trip_purpose        VARCHAR(500),
    request_id          BIGINT,
    CONSTRAINT fk_log_vehicle FOREIGN KEY (vehicle_id) REFERENCES vehicle (id),
    CONSTRAINT fk_log_request FOREIGN KEY (request_id) REFERENCES vehicle_request (id),
    CONSTRAINT ck_log_odometer CHECK (end_odometer IS NULL OR start_odometer IS NULL OR end_odometer >= start_odometer)
);

CREATE INDEX idx_log_vehicle ON vehicle_daily_log (vehicle_id);
CREATE INDEX idx_log_date ON vehicle_daily_log (log_date);
CREATE INDEX idx_log_request ON vehicle_daily_log (request_id);
