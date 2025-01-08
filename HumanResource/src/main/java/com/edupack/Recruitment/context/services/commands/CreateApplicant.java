package com.edupack.Recruitment.context.services.commands;

import com.edupack.commons.enums.Gender;
import com.edupack.enums.MaritalStatus;
import com.edupack.enums.Status;
import com.edupack.enums.Title;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.Data;

import jakarta.persistence.Column;
import jakarta.persistence.Temporal;
import jakarta.persistence.TemporalType;
import jakarta.validation.constraints.NotBlank;
import java.util.Date;

/**
 * @author knowhow
 * @Project IntelliJ IDEA
 * @Package com.edupack.Recruitment.context.com.edupack.projects.services.commands
 * @Date 15/11/2022
 */
@Data
public class CreateApplicant {
    /* Created by knowhow on 15/11/2022 */

    @JsonIgnore
    private Long id;

    @NotBlank(message = "Firstname should be provided")
    private String firstname;

    private String middlename;

    @NotBlank(message = "Title should be provided")
    private Title title;

    @NotBlank(message = "Lastname should be provided")
    private String lastname;

    @NotBlank(message = "Date of birth should be provided")
    @Temporal(TemporalType.DATE)
    @JsonFormat(pattern = "dd/MM/yyyy", shape = JsonFormat.Shape.STRING, timezone = "Africa/Harare", locale = "en_ZW")
    private Date dateOfBirth;

    @NotBlank(message = "Nationality should be provided")
    private String nationality;

    @NotBlank(message = "National Id should be provided")
    private String nationalId;

    @NotBlank(message = "Email should be provided")
    private String email;

    @NotBlank(message = "Email should be provided")
    private String address;

    @NotBlank(message = "Contact should be provided")
    private String contact;

    @NotBlank(message = "Vacant should be provided")
    private long vacant;

    @NotBlank(message = "Vacant should be provided")
    private long stage;

    @NotBlank(message = "Resume should be provided pdf with qualifications")
    private String resume;

    private Status status;

    @NotBlank(message = "Marital status should be provided")
    private MaritalStatus maritalStatus;

    @NotBlank(message = "Gender should be provided")
    private Gender gender;
}
 