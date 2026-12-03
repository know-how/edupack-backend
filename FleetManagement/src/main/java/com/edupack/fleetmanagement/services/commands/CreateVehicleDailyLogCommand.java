package com.edupack.fleetmanagement.services.commands;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;

@Data
public class CreateVehicleDailyLogCommand {

    @NotNull
    private LocalDate logDate;

    @NotNull
    private Long vehicleId;

    @Size(max = 120)
    private String driverName;

    private Double startOdometer;

    private Double endOdometer;

    private Double distanceTravelled;

    private Double fuelLitres;

    private BigDecimal fuelCost;

    @Size(max = 500)
    private String maintenanceNotes;

    @Size(max = 500)
    private String tripPurpose;

    private Long requestId;
}
