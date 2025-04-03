package com.edupack.Recruitment.context.services.commands;

import com.edupack.enums.EducationLevel;
import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import lombok.Data;

import jakarta.validation.constraints.NotBlank;

/**
 * @author knowhow
 * @Project IntelliJ IDEA
 * @Package com.edupack.Recruitment.context.com.edupack.projects.services.commands
 * @Date 3/3/2023
 */
@Data
public class CreateEducation {
    /* Created by knowhow on 3/3/2023 */
    @JsonIgnore
    private Long id;

    @NotBlank(message="School should be provided")
    private String school;

    @NotBlank(message = "Level should be provided")
    @Enumerated(EnumType.STRING)
    private EducationLevel level;

    @NotBlank(message = "Applicant should be provided")
    private Long applicant;
}
 