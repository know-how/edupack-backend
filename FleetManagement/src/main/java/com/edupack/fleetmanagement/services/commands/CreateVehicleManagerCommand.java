package com.edupack.fleetmanagement.services.commands;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class CreateVehicleManagerCommand {

    private Long id;

    @NotBlank
    @Size(max = 120)
    private String name;

    @Email
    @Size(max = 150)
    private String email;

    @Size(max = 30)
    private String phoneNumber;
}
