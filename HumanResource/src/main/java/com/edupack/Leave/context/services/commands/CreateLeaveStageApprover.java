package com.edupack.Leave.context.services.commands;

import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.Data;

import jakarta.validation.constraints.NotBlank;

/**
 * @author knowhow
 * @Project edupack-backend
 * @Package com.edupack.Leave.context.services.commands
 * @Date 15/09/2023
 */
@Data
public class CreateLeaveStageApprover {
    @JsonIgnore
    private Long id;

    @NotBlank(message = "Approver Should be provided")
    private Long approver;

    @NotBlank(message = "Stage should be provided")
    private Long stage;
}
