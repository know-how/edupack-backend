package com.edupack.Recruitment.context.services.commands;

import com.edupack.commons.enums.Gender;
import com.edupack.enums.MaritalStatus;
import com.edupack.enums.EmploymentStatus;
import com.edupack.enums.Title;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import com.fasterxml.jackson.datatype.jsr310.deser.LocalDateDeserializer;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import lombok.Data;

import jakarta.persistence.Temporal;
import jakarta.persistence.TemporalType;
import jakarta.validation.constraints.NotBlank;

import java.time.LocalDate;
import java.util.List;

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
    // @Temporal(TemporalType.DATE)
    @JsonDeserialize(using = LocalDateDeserializer.class)
    @JsonFormat(pattern = "dd/MM/yyyy", shape = JsonFormat.Shape.STRING, timezone = "Africa/Harare", locale = "en_ZW")
    private LocalDate dateOfBirth;

    @NotBlank(message = "Nationality should be provided")
    private String nationality;

    @NotBlank(message = "National Id should be provided")
    private String nationalId;

    @NotBlank(message = "Email should be provided")
    private String email;

    @NotBlank(message = "Email should be provided")
    private String address;

    @NotBlank(message = "Contact should be provided")
    private String phoneNumber;

    @NotBlank(message = "Vacant should be provided")
    private Long vacant;

    @NotBlank(message = "Vacant should be provided")
    private Long stage;

    @NotBlank(message = "Resume should be provided pdf with qualifications")
    private String resume;

    @Enumerated(EnumType.STRING)
    private EmploymentStatus employmentStatus;

    @NotBlank(message = "Marital status should be provided")
    private MaritalStatus maritalStatus;

    @NotBlank(message = "Gender should be provided")
    private Gender gender;

    private List<CreateEducation> educations;
    private List<CreateExperience> experiences;
    private List<CreateSkills> skills;
}
 