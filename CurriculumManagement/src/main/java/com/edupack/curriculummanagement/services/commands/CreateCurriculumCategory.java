package com.edupack.curriculummanagement.services.commands;

import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.Data;

import jakarta.validation.constraints.NotBlank;

/**
 * @author knowhow
 * @Project IntelliJ IDEA
 * @Package com.edupack.curriculummanagement.services.commands
 * @Date 17/8/2023
 */
@Data
public class CreateCurriculumCategory {
    /* Created by knowhow on 17/8/2023 */

    @JsonIgnore
    private Long id;

    @NotBlank(message = "Category name should be provided")
    private String category;

    @NotBlank(message = "Category description should be provided")
    private String description;
}
 