package com.edupack.fleetmanagement.Model;

import com.edupack.commons.jpa.Models.BaseEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDate;

/**
 * Vehicle requisition workflow entity. Maps the Flyway V8 {@code vehicle_request}
 * table. Lifecycle (DB CHECK {@code ck_request_status}):
 * REQUESTED -> APPROVED -> ASSIGNED -> COMPLETED
 * REQUESTED / APPROVED -> CANCELLED
 * REQUESTED -> REJECTED
 */
@Entity
@Table(name = "vehicle_request",
        uniqueConstraints = @UniqueConstraint(name = "uk_vehicle_request_reference", columnNames = "request_reference"))
@Data
@EqualsAndHashCode(callSuper = true)
public class VehicleRequest extends BaseEntity {

    @Column(name = "request_reference", nullable = false, length = 30)
    private String requestReference;

    @Column(name = "requested_by", nullable = false, length = 120)
    private String requestedBy;

    @Column(length = 120)
    private String department;

    @Column(nullable = false, length = 500)
    private String purpose;

    @Column(length = 120)
    private String destination;

    @Column(name = "passenger_count")
    private Integer passengerCount = 1;

    @Column(name = "date_needed")
    private LocalDate dateNeeded;

    @Column(name = "return_date")
    private LocalDate returnDate;

    @Column(nullable = false, length = 20)
    private String status = "REQUESTED";

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "vehicle_id")
    private Vehicle vehicle;

    @Column(name = "driver_name", length = 120)
    private String driverName;

    @Column(name = "approved_by", length = 120)
    private String approvedBy;

    @Column(name = "approval_date")
    private LocalDate approvalDate;

    @Column(name = "approval_comment", length = 500)
    private String approvalComment;

    @Column(name = "trip_start_odometer")
    private Double tripStartOdometer;

    @Column(name = "trip_end_odometer")
    private Double tripEndOdometer;
}
