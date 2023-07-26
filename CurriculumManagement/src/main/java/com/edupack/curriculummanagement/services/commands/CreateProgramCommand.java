package com.edupack.curriculummanagement.services.commands;

import com.edupack.curriculummanagement.Models.Enums.StudyMode;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.Data;

import javax.persistence.*;
import javax.validation.constraints.NotBlank;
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

    @NotBlank(message = "Program start date for applications should be provided")
    @Temporal(TemporalType.DATE)
    @JsonFormat(pattern = "dd/MM/yyyy", shape = JsonFormat.Shape.STRING, timezone = "Africa/Harare", locale = "en_ZW")
    private Date applicationStartDate;

    @NotBlank(message = "Program closing date for applications should be provided")
    @Temporal(TemporalType.DATE)
    @JsonFormat(pattern = "dd/MM/yyyy", shape = JsonFormat.Shape.STRING, timezone = "Africa/Harare", locale = "en_ZW")
    private Date applicationClosingDate;
}
 