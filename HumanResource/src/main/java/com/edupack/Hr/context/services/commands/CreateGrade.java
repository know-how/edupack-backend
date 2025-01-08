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
public class CreateGrade {
    /* Created by knowhow on 14/11/2022 */

    @JsonIgnore
    private long id;

    @NotBlank(message = "Grade should be provided")
    private String grade;
}
 