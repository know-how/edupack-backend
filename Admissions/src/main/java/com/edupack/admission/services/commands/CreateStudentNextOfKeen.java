package com.edupack.admission.services.commands;

import com.edupack.commons.enums.Gender;
import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.Data;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

/**
 * @author knowhow
 * @Project IntelliJ IDEA
 * @Package com.edupack.hr.com.edupack.settings.Services.commands.create
 * @Date 10/11/2022
 */
@Data
public class CreateStudentNextOfKeen {
    /* Created by knowhow on 10/11/2022 */

    @JsonIgnore
    long id;

    @NotBlank(message = "Fullname should be provided")
    private String fullname;

    @NotNull(message = "Gender should be provided")
    private Gender gender;

    @NotBlank(message = "Gender should be provided")
    private String relationship;

    @NotBlank(message = "Phone number should be provided")
    private String phoneNumber;

    private long student;
}
 