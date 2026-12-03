package com.edupack.fleetmanagement.Model;

import com.edupack.commons.jpa.Models.BaseEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDate;

/**
 * Fleet vehicle master data. Maps the Flyway V8 {@code vehicle} table.
 * Status / type / fuel values are constrained by DB CHECK constraints
 * (V8__fleet_management.sql) and validated on the service layer.
 */
@Entity
@Table(name = "vehicle",
        uniqueConstraints = @UniqueConstraint(name = "uk_vehicle_registration", columnNames = "registration_number"))
@Data
@EqualsAndHashCode(callSuper = true)
public class Vehicle extends BaseEntity {

    @Column(name = "registration_number", nullable = false, length = 30)
    private String registrationNumber;

    @Column(nullable = false, length = 60)
    private String make;

    @Column(nullable = false, length = 60)
    private String model;

    @Column(name = "model_year")
    private Integer modelYear;

    @Column(length = 30)
    private String color;

    @Column(name = "vehicle_type", nullable = false, length = 20)
    private String vehicleType = "SEDAN";

    @Column(name = "fuel_type", nullable = false, length = 20)
    private String fuelType = "PETROL";

    @Column
    private Integer capacity = 4;

    @Column(name = "current_mileage")
    private Double currentMileage = 0.0;

    @Column(name = "insurance_expiry")
    private LocalDate insuranceExpiry;

    @Column(name = "license_expiry")
    private LocalDate licenseExpiry;

    @Column(nullable = false, length = 20)
    private String status = "AVAILABLE";

    @Column(name = "assigned_driver", length = 120)
    private String assignedDriver;

    @Column(length = 500)
    private String notes;
}
