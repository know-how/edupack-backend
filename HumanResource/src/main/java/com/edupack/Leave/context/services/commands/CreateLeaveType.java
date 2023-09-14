package com.edupack.Leave.context.services.commands;

import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.Data;

import javax.validation.constraints.NotBlank;

@Data
public class CreateLeaveType {
    @JsonIgnore
    private Long id;

    @NotBlank(message = "Name should be provided")
    private String name;

    @NotBlank(message = "Description should be provided")
    private String description;

    @NotBlank(message = "Eligibility criteria should be provided")
    private String eligibilityCriteria;

    @NotBlank(message = "Duration should be provided")
    private Integer duration;

    @NotBlank(message = "Accrual rate should be provided")
    private String accrualRate;

    @NotBlank(message = "Maximum accumulation should be provided")
    private Integer maximumAccumulation;

    private String documentationRequirements;

    private String approvalProcess;

    private boolean carryoverAllowed;

    private String usageRestrictions;

}
