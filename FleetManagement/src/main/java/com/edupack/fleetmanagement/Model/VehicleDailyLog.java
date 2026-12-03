package com.edupack.fleetmanagement.Model;

import com.edupack.commons.jpa.Models.BaseEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.Index;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Daily trip / fuel / maintenance log per vehicle. Maps the Flyway V8
 * {@code vehicle_daily_log} table. Odometer ordering is enforced by the
 * {@code ck_log_odometer} CHECK constraint.
 */
@Entity
@Table(name = "vehicle_daily_log",
        indexes = @Index(name = "idx_log_date", columnList = "log_date"))
@Data
@EqualsAndHashCode(callSuper = true)
public class VehicleDailyLog extends BaseEntity {

    @Column(name = "log_date", nullable = false)
    private LocalDate logDate;

    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "vehicle_id", nullable = false)
    private Vehicle vehicle;

    @Column(name = "driver_name", length = 120)
    private String driverName;

    @Column(name = "start_odometer")
    private Double startOdometer;

    @Column(name = "end_odometer")
    private Double endOdometer;

    @Column(name = "distance_travelled")
    private Double distanceTravelled;

    @Column(name = "fuel_litres")
    private Double fuelLitres;

    @Column(name = "fuel_cost", precision = 19, scale = 4)
    private BigDecimal fuelCost;

    @Column(name = "maintenance_notes", length = 500)
    private String maintenanceNotes;

    @Column(name = "trip_purpose", length = 500)
    private String tripPurpose;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "request_id")
    private VehicleRequest request;
}
