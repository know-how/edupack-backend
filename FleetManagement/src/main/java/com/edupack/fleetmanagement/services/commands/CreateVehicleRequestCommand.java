package com.edupack.fleetmanagement.services.commands;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.time.LocalDate;

@Data
public class CreateVehicleRequestCommand {

    @Size(max = 30)
    private String requestReference;

    @NotBlank
    @Size(max = 120)
    private String requestedBy;

    @Size(max = 120)
    private String department;

    @NotBlank
    @Size(max = 500)
    private String purpose;

    @Size(max = 120)
    private String destination;

    private Integer passengerCount = 1;

    @NotNull
    private LocalDate dateNeeded;

    private LocalDate returnDate;

    private Long vehicleId;

    @Size(max = 120)
    private String driverName;
}
