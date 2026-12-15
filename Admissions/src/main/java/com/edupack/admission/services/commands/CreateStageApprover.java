package com.edupack.admission.services.commands;

import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.Data;

import jakarta.validation.constraints.Min;

/**
 * @author knowhow
 * @Project IntelliJ IDEA
 * @Package com.edupack.hr.com.edupack.settings.Services.commands.create
 * @Date 10/11/2022
 */
@Data
public class CreateStageApprover {
    /* Created by knowhow on 10/11/2022 */

    @JsonIgnore
    private long id;

    @Min(value = 1, message = "Stage should be provided")
    private long stage;

    @Min(value = 1, message = "Approver should be provided")
    private long employee;
}
 