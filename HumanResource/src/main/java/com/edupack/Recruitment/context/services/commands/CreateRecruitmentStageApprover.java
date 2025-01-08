package com.edupack.Recruitment.context.services.commands;

import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.Data;

import jakarta.validation.constraints.NotBlank;

/**
 * @author knowhow
 * @Project IntelliJ IDEA
 * @Package com.edupack.Recruitment.context.com.edupack.projects.services.commands
 * @Date 5/3/2023
 */
@Data
public class CreateRecruitmentStageApprover {
    /* Created by knowhow on 5/3/2023 */

    @JsonIgnore
    private Long id;

    @NotBlank(message = "Approver Should be provided")
    private Long approver;

    @NotBlank(message = "Stage should be provided")
    private Long stage;
}
 