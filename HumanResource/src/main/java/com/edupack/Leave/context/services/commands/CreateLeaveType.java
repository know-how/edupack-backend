package com.edupack.Leave.context.services.commands;

import com.edupack.Leave.context.Models.HumanResourceLeaveAccrual;
import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.Data;

import jakarta.validation.constraints.NotBlank;

import java.util.List;

/**
 * @author knowhow
 * @Project edupack-backend
 * @Package com.edupack.Leave.context.Models
 * @Date 15/09/2023
 */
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

    @NotBlank(message = "Is it a paid leave")
    private Boolean isPaid;

    @NotBlank(message = "Accrual rate should be provided")
    private Double accrualRate;

    @NotBlank(message = "Maximum accumulation should be provided")
    private Integer maximumAccumulation;

    private List<Long> documentationRequirements;

    private Boolean carryoverAllowed;

    private String usageRestrictions;

    private Boolean isRecurring;
}
