package com.edupack.parameters.institute.context;

import lombok.Data;

import jakarta.validation.constraints.NotBlank;
import java.time.LocalDate;

@Data
public class CreateAccreditationCommand {

    @NotBlank(message = "Accreditation name should be provided")
    private String name;

    @NotBlank(message = "Issuing body should be provided")
    private String issuingBody;

    private LocalDate dateIssued;

    private LocalDate expiryDate;

    private LocalDate renewalDate;

    private LocalDate reviewDate;

    private Long instituteId;
}
