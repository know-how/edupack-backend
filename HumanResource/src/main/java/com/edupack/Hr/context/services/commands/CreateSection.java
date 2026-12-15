package com.edupack.Hr.context.services.commands;

import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.Data;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;

/**
 * @author knowhow
 * @Project IntelliJ IDEA
 * @Package com.edupack.hr.context.com.edupack.projects.services.Create
 * @Date 14/11/2022
 */
@Data
public class CreateSection {
    /* Created by knowhow on 14/11/2022 */
    @JsonIgnore
    private long id;

    @NotBlank(message = "Section name should be provided")
    private String name;

    @NotBlank(message = "Section code should be provided")
    private String code;

    @NotBlank(message = "Section description should be provided")
    private String description;

    @Min(value = 1, message = "Sub department should be provided")
    private long subDepartment;
}
 