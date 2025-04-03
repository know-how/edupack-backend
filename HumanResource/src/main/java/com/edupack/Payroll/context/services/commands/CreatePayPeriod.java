package com.edupack.Payroll.context.services.commands;

import com.edupack.parameters.enums.Cycle;
import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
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
public class CreatePayPeriod {
    @JsonIgnore
    private Long id;

    @NotBlank(message = "Start Date should be provided")
    private LocalDate startDate;

    @NotBlank(message = "End Date should be provided")
    private LocalDate endDate;

    @NotBlank(message = "Pay Date should be provided")
    private LocalDate payDate;

    @NotBlank(message = "Period Type should be provided")
    @Enumerated(EnumType.STRING)
    private Cycle periodType;

    private Boolean isActive;
}