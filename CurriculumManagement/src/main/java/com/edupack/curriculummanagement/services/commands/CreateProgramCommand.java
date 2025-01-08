package com.edupack.curriculummanagement.services.commands;

import com.edupack.curriculummanagement.Models.Enums.StudyMode;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.Data;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import java.util.Date;

/**
 * @author knowhow
 * @Project IntelliJ IDEA
 * @Package com.edupack.hr.com.edupack.settings.Services.commands.create
 * @Date 10/11/2022
 */
@Data
public class CreateProgramCommand {
    /* Created by knowhow on 10/11/2022 */

    @JsonIgnore
    private long id;

    @NotBlank(message = "Program name should be provided")
    private String name;

    @NotBlank(message = "Program name should be provided")
    private String code;


    @NotBlank(message = "Program duration should be provided")
    private String duration;

    @NotBlank(message = "Program school should be provided")
    private long subDepartment;

    @NotBlank(message = "Program study should be provided")
    private StudyMode studyMode;

    @NotBlank(message = "Program description should be provided")
    private String description;

}
 