package com.edupack.Payroll.context.services.commands;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.time.LocalDate;
import java.util.List;

/**
 * @Author : Knowleldge Kwaramba
 * @Project : edupack-backend
 * @Package : com.edupack.Payroll.context.services.commands
 * @DATE : 09/10/2025-12:16
 */
@Data
public class BatchEmployee {
    private Long payComponentId; // The ID for "Gym Membership Subsidy"

    @NotEmpty // Ensure the list is not empty
    private List<Long> employeeIds; // The list of selected employee IDs

    @NotNull
    private java.math.BigDecimal amount;

    @NotNull
    private LocalDate startDate;

    private LocalDate endDate;

    @NotNull
    private Boolean isRecurring;

    private java.math.BigDecimal companyAmount;
}
