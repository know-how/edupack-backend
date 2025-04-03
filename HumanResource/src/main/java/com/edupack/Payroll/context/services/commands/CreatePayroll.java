package com.edupack.Payroll.context.services.commands;

import com.edupack.enums.PayrollStatus;
import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import lombok.Data;

import jakarta.validation.constraints.NotBlank;

import java.time.LocalDate;
import java.util.Date;
import java.util.List;

/**
 * @author knowhow
 * @Project edupack-backend
 * @Package com.edupack.Payroll.context.services.commands
 * @Date 25/09/2023
 */
@Data
public class CreatePayroll {
    @JsonIgnore
    private Long id;

    private Long payPeriod;
    @NotBlank(message = "Payroll Date should be provided")
    private LocalDate payrollDate;

    @Enumerated(EnumType.STRING)
    private PayrollStatus status;

}
