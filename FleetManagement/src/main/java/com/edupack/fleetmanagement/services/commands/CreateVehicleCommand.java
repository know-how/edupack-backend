package com.edupack.fleetmanagement.services.commands;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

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
}
