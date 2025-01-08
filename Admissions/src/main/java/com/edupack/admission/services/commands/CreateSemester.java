package com.edupack.admission.services.commands;

import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.Data;

import jakarta.validation.constraints.NotBlank;

/**
 * @author knowhow
 * @Project IntelliJ IDEA
 * @Package com.edupack.hr.com.edupack.settings.Services.commands
 * @Date 12/11/2022
 */
@Data
public class CreateSemester {
    /* Created by knowhow on 12/11/2022 */

    @JsonIgnore
    private long id;

    @NotBlank(message = "Semester name should be provided")
    private String name;

    private String description;
}
 