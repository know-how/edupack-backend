package com.edupack.Hr.context.services.commands;

import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.Data;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;

/**
 * @author knowhow
 * @Project IntelliJ IDEA
 * @Package com.edupack.hr.com.edupack.settings.Services.Create
 * @Date 8/11/2022
 */
@Data
public class SubDepartmentCommand {
    /* Created by knowhow on 8/11/2022 */

    @JsonIgnore
    private long id;

    @NotBlank(message = "Sub Department name should be provided")
    private String name;

    @NotBlank(message = "Sub Department code should be provided")
    private String code;

    @Min(value = 1, message = "Department should be provided")
    private long department;

    private String description;
}
 