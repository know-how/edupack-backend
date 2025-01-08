package com.edupack.admission.services.commands;

import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.Data;

import jakarta.validation.constraints.NotBlank;

/**
 * @author knowhow
 * @Project IntelliJ IDEA
 * @Package com.edupack.hr.com.edupack.settings.Services.commands
 * @Date 11/11/2022
 */
@Data
public class CreateStageHistory {
    /* Created by knowhow on 11/11/2022 */

    @JsonIgnore
    private long id;

    private String comment;
    private String outcome;

    @NotBlank(message = "Stage should be provided")
    private long stage;

    @NotBlank(message = "Approver should be provided")
    private long employee;

    @NotBlank(message = "Student should be provided")
    private long student;
}
 