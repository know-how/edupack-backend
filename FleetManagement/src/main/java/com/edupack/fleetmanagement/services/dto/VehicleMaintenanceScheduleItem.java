package com.edupack.fleetmanagement.services.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

/**
 * Maintenance scheduler row — one entry per expiring document
 * (LICENSE or INSURANCE) for a vehicle, with days remaining.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class VehicleMaintenanceScheduleItem {

    private Long vehicleId;
    private String registrationNumber;
    private String make;
    private String model;
    private String vehicleType;
    private String status;
    /** LICENSE | INSURANCE */
    private String documentType;
    private LocalDate expiryDate;
    private long daysRemaining;
}
