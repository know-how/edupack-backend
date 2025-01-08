package com.edupack.Hr.context.services.commands;

import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.Data;

import jakarta.validation.constraints.NotBlank;

/**
 * @author knowhow
 * @Project IntelliJ IDEA
 * @Package com.edupack.hr.com.edupack.settings.Services.commands.create
 * @Date 10/11/2022
 */
@Data
public class CreateDepartment {
    /* Created by knowhow on 10/11/2022 */

    @JsonIgnore
    private Long id;

    @NotBlank(message = "Department name should be provided")
    private String name;

    @NotBlank(message = "Department code should be provided")
    private String code;

    @NotBlank(message = "Department description should be provided")
    private String description;

    private Boolean isActive;
}
 