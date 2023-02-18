package com.edupack.Recruitment.context.services.commands;

import com.edupack.Recruitment.context.models.RecruitmentJobVacant;
import com.edupack.Recruitment.context.models.enums.Status;
import com.edupack.hr.context.models.Gender;
import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.Data;

import javax.persistence.*;
import javax.validation.constraints.NotBlank;

/**
 * @author knowhow
 * @Project IntelliJ IDEA
 * @Package com.edupack.Recruitment.context.services.commands
 * @Date 15/11/2022
 */
@Data
public class CreateApplicant {
    /* Created by knowhow on 15/11/2022 */

    @JsonIgnore
    private Long id;

    @NotBlank(message = "Firstname should be provided")
    private String firstname;

    @NotBlank(message = "Lastname should be provided")
    private String lastname;

    @NotBlank(message = "Date of birth should be provided")
    private String date_of_birth;

    @NotBlank(message = "Nationality should be provided")
    private String nationality;

    @NotBlank(message = "Email should be provided")
    private String email;

    @NotBlank(message = "Contact should be provided")
    private String contact;

    @NotBlank(message = "Vacant should be provided")
    private long vacant;

    @NotBlank(message = "Resume should be provided pdf with qualifications")
    private String resume;

    private Status status;

    @NotBlank(message = "Gender should be provided")
    private Gender gender;
}
 