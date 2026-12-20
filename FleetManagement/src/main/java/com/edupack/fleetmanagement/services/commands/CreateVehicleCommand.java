package com.edupack.fleetmanagement.services.commands;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;

@Data
public class CreateVehicleCommand {

    private Long id;

    @NotBlank
    @Size(max = 30)
    private String registrationNumber;

    @NotBlank
    @Size(max = 60)
    private String make;

    @NotBlank
    @Size(max = 60)
    private String model;

    private Integer modelYear;

    @Size(max = 30)
    private String color;

    @NotBlank
    @Size(max = 20)
    private String vehicleType = "SEDAN";

    @NotBlank
    @Size(max = 20)
    private String fuelType = "PETROL";

    private Integer capacity = 4;

    private Double currentMileage = 0.0;

    private LocalDate insuranceExpiry;

    private LocalDate licenseExpiry;

    @Size(max = 20)
    private String status = "AVAILABLE";

    @Size(max = 120)
    private String assignedDriver;

    @Size(max = 500)
    private String notes;

    // ---- Fixed-asset / finance linkage ----------------------------------------

    /** Optional existing asset to link instead of creating a new register item. */
    private Long assetId;

    private Long campusId;

    private Long locationId;

    private Long costCenterId;

    private Long departmentId;

    @Size(max = 32)
    private String fundSource;

    private BigDecimal acquisitionCost;

    private LocalDate acquisitionDate;

    private Integer usefulLifeMonths;

    private BigDecimal residualValue;

    @Size(max = 32)
    private String depreciationMethod;

    private Boolean capitalize;

    private Long budgetId;

    @Size(max = 20)
    private String creditAccountNumber;

    private Long fiscalYearId;

    // ---- Cross-campus movement (routed through asset transfer workflow) -------

    @Size(max = 500)
    private String transferReason;

    private LocalDate transferEffectiveDate;

    @Size(max = 160)
    private String requestedBy;

    @Size(max = 160)
    private String fundingClearanceReference;
}
