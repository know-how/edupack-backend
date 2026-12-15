package com.edupack.fleetmanagement.services.commands;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.time.LocalDate;

@Data
public class CreateVehicleLicenseCommand {

    private Long id;

    @NotNull
    private Long vehicleId;

    @NotBlank
    @Size(max = 50)
    private String licenseType;

    private LocalDate validFrom;

    private LocalDate validUntil;
}
