package com.edupack.parameters.institute.context;

import lombok.Data;

import jakarta.validation.constraints.NotBlank;
import java.time.LocalDate;

@Data
public class CreateLegalEntityCommand {

    @NotBlank(message = "Legal entity name should be provided")
    private String name;

    @NotBlank(message = "Registration number should be provided")
    private String registrationNumber;

    private String taxId;

    private LocalDate dateRegistered;

    /** Optional: leave null when the entity does not expire. */
    private LocalDate expirationDate;

    private Long instituteId;
}
