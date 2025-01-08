package com.edupack.Hr.context.services.commands;

import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.Data;

import jakarta.validation.constraints.NotBlank;

/**
 * @author knowhow
 * @Project edupack-backend
 * @Package com.edupack.Hr.context.services.commands
 * @Date 25/09/2023
 */
@Data
public class CreateBaseSalary {
    @JsonIgnore
    private Long id;

    @NotBlank(message = "Description name for employees with this base salary should be provided")
    private String name;

    @NotBlank(message = "Base Salary should be provided")
    private Double salary;

}
