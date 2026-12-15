package com.edupack.curriculummanagement.services.commands;

import com.edupack.curriculummanagement.Models.Enums.StudyMode;
import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.Data;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

/**
 * @author knowhow
 * @Project IntelliJ IDEA
 * @Package com.edupack.hr.com.edupack.settings.Services.commands.create
 * @Date 10/11/2022
 */
@Data
public class CreateCurriculumProgram {
    /* Created by knowhow on 10/11/2022 */

    @JsonIgnore
    private long id;

    @NotBlank(message = "Program name should be provided")
    private String name;

    @NotBlank(message = "Program name should be provided")
    private String code;


    @NotBlank(message = "Program duration should be provided")
    private String duration;

    @Min(value = 1, message = "Program school should be provided")
    private long subDepartment;

    @NotNull(message = "Program study should be provided")
    private StudyMode studyMode;

    @NotBlank(message = "Program description should be provided")
    private String description;

    private Long curriculumOutcome;

}
 