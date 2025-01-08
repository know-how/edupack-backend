package com.edupack.Recruitment.context.services.commands;

import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.Data;

import jakarta.validation.constraints.NotBlank;

/**
 * @author knowhow
 * @Project IntelliJ IDEA
 * @Package com.edupack.Recruitment.context.com.edupack.projects.services.commands
 * @Date 15/11/2022
 */
@Data
public class CreateJobCategory {
    /* Created by knowhow on 15/11/2022 */
    @JsonIgnore
    private long id;

    @NotBlank(message = "Category name should be provided")
    private String category;

    @NotBlank(message = "Category name should be provided")
    private String description;
}
 