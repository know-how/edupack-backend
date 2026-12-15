package com.edupack.admission.services.commands;

import com.edupack.admission.Models.Enums.ApplictionProgress;
import com.edupack.commons.enums.Gender;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.Data;

import jakarta.persistence.Temporal;
import jakarta.persistence.TemporalType;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;
import java.util.Date;
import java.util.Date;

/**
 * @author knowhow
 * @Project IntelliJ IDEA
 * @Package com.edupack.hr.com.edupack.settings.Services.commands.create
 * @Date 9/11/2022
 */
@Data
public class CreateStudentCommand {
    /* Created by knowhow on 9/11/2022 */

    @JsonIgnore
    private long id;

    @NotBlank(message = "First name should be provided")
    private String firstname;

    private String middlename;

    @NotBlank(message = "Last name should be provided")
    private String lastname;

    @NotNull(message = "Gender should be provided")
    private Gender gender;


    private ApplictionProgress applicationStatus;

    private String studentNumber;

    @NotBlank(message = "National id should be provided")
    private String nationalId;

    @NotBlank(message = "Nationality should be provided")
    private String nationality;

    @NotBlank(message = "Email should be provided")
    @Email(message = "Provide a valid email")
    private String email;


    private Boolean is_active;

    @NotBlank(message = "Address should be provided")
    private String physicalAddress;

    @NotBlank(message = "Contact should be provided")
    private String contact;

    @NotBlank(message = "Second contact should be provided")
    private String altcontact;


    @NotNull(message = "Date of application should be provided")
    // @Temporal(TemporalType.DATE)
    @JsonFormat(pattern = "dd/MM/yyyy", shape = JsonFormat.Shape.STRING, timezone = "Africa/Harare", locale = "en_ZW")
    private LocalDate applicationDate;

}
 