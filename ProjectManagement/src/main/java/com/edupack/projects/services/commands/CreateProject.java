package com.edupack.projects.services.commands;

import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.Data;

import jakarta.validation.constraints.NotBlank;

/**
 * @author knowhow
 * @Project IntelliJ IDEA
 * @Package com.edupack.projects.services.commands
 * @Date 22/7/2023
 */
@Data
public class CreateProject {
    /* Created by knowhow on 22/7/2023 */

    @JsonIgnore
    private Long id;

    @NotBlank(message = "Project name should be provided")
    private String name;

    @NotBlank(message = "Project code should be provided")
    private String code;

    @NotBlank(message = "Project description should be provided")
    private String description;
}
 