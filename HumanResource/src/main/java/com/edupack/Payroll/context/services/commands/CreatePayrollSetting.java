package com.edupack.Payroll.context.services.commands;

import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.Data;

import jakarta.validation.constraints.NotBlank;

/**
 * @author knowhow
 * @Project edupack-backend
 * @Package com.edupack.Payroll.context.services.commands
 * @Date 25/09/2023
 */
@Data
public class CreatePayrollSetting {
    @JsonIgnore
    private Long id;

    @NotBlank(message = "Salar processing period should be provided")
    private String period;

}
