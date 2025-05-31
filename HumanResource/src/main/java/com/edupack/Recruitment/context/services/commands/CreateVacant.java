package com.edupack.Recruitment.context.services.commands;

import com.edupack.enums.EmploymentType;
import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import lombok.Data;

import jakarta.validation.constraints.NotBlank;

import java.time.LocalDate;
import java.util.Date;

/**
 * @author knowhow
 * @Project IntelliJ IDEA
 * @Package com.edupack.Recruitment.context.com.edupack.projects.services.commands
 * @Date 15/11/2022
 */
@Data
public class CreateVacant {
    /* Created by knowhow on 15/11/2022 */

    @JsonIgnore
    private Long id;

    @NotBlank(message = "Title/Designation should be provided")
    private Long designation;

    @NotBlank(message = "Job category should be provided")
    private Long category;

    @NotBlank(message = "Department should be provided")
    private Long subDepartment;

    private Long section;

    @NotBlank(message = "Opening date should be provided")
    private LocalDate openingDate;

    @NotBlank(message = "Closing Date should be provided")
    private LocalDate closingDate;

    @NotBlank(message = "Description should be provided")
    private String description;

    private Boolean departmentRequest;

    @NotBlank(message = "Required number should be provided")
    private Integer required;

    @Enumerated(EnumType.STRING)
    @NotBlank(message = "Job type should be provided")
    private EmploymentType jobType;

}
 