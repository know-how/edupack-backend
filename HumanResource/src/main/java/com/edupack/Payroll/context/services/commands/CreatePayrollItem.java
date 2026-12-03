package com.edupack.Payroll.context.services.commands;

import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * @Author : Knowleldge Kwaramba
 * @Project : edupack-backend
 * @Package : com.edupack.Payroll.context.services.commands
 * @DATE : 01/22/2025
 */
@Data
public class CreatePayrollItem {
    @JsonIgnore
    private Long id;

    private Long payrollId; // Changed to Long

    private Long employeeId; // Changed to Long

    private Long payComponentId; // Changed to Long

    private BigDecimal amount;

    private Double quantity;

    private Boolean isTaxable;

    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;
}
