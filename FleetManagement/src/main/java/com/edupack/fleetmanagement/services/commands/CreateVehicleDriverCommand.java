package com.edupack.fleetmanagement.services.commands;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class CreateVehicleDriverCommand {

    private Long id;

    @NotBlank
    @Size(max = 120)
    private String name;

    @Size(max = 50)
    private String licenseClass;

    @Size(max = 60)
    private String licenseNumber;

    @Size(max = 1000)
    private String licenseCopyUrl;
}
