package com.edupack.Payroll.context.services.commands;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

import java.time.LocalDate;
import java.util.Date;

/**
 * @Author : Knowleldge Kwaramba
 * @Project : edupack-backend
 * @Package : com.edupack.Payroll.context.services.commands
 * @DATE : 01/22/2025
 */
@Data
public class CreateContribution {
    @JsonIgnore
    private Long id;

    @JsonIgnore
    private Long employeeId; // Changed to Long

//    private Long contributionType; // Changed to Long

    private Long componentId;

    private LocalDate startDate;

    private LocalDate endDate;

    @NotBlank(message = "Employee Amount should be provided")
    private Double employeeAmount;

    @NotBlank(message = "Company Amount should be provided")
    private Double companyAmount;

    private Boolean isRecurring;
}