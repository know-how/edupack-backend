package com.edupack.Payroll.context.services.commands;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

import java.time.LocalDate;
import java.util.Date;
import java.time.LocalDateTime;

/**
 * @Author : Knowleldge Kwaramba
 * @Project : edupack-backend
 * @Package : com.edupack.Payroll.context.services.commands
 * @DATE : 01/22/2025
 */
@Data
public class CreateTimeOff {
    @JsonIgnore
    private Long id;

    @JsonIgnore
    private Long employeeId; // Changed to Long

    private Long timeOffTypeId; // Changed to Long
    @NotBlank(message = "Start Date should be provided")

    private LocalDate startDate;

    @NotBlank(message = "End Date should be provided")
    private LocalDate endDate;

    private Double duration;

    private String status;
}