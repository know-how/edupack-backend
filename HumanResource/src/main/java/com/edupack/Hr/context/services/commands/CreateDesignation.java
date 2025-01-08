package com.edupack.Hr.context.services.commands;

import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.Data;

import jakarta.validation.constraints.NotBlank;

/**
 * @author knowhow
 * @Project IntelliJ IDEA
 * @Package com.edupack.hr.context.com.edupack.projects.services.Create
 * @Date 14/11/2022
 */
@Data
public class CreateDesignation {
    /* Created by knowhow on 14/11/2022 */

    @JsonIgnore
    private Long id;

    @NotBlank(message = "Title is required")
    private String title;

    @NotBlank(message = "Grade is required")
    private Long grade;

    private String description;
}
 