package com.edupack.parameters.institute.context;

import lombok.Data;

import jakarta.validation.constraints.NotBlank;

@Data
public class CreateInstituteValueCommand {

    @NotBlank(message = "Value title should be provided")
    private String title;

    @NotBlank(message = "Value description should be provided")
    private String description;

    private Long instituteId;
}
