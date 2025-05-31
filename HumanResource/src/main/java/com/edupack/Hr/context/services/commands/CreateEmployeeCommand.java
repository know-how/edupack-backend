package com.edupack.Hr.context.services.commands;

import com.edupack.commons.enums.Gender;
import com.edupack.enums.*;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import lombok.Data;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

import java.time.LocalDate;

/**
 * @author knowhow
 * @Project IntelliJ IDEA
 * @Package com.edupack.hr.com.edupack.settings.Services.Create
 * @Date 8/11/2022
 */

@Data
public class CreateEmployeeCommand {
    /* Created by knowhow on 8/11/2022 */

    @JsonIgnore
    private Long id;

    @NotBlank(message = "First name should be provided")
    private String firstname;

    @NotBlank(message = "Last name should be provided")
    private String lastname;

    @NotBlank(message = "Employee number should be provided")
    private String ecnumber;

    private String middlename;

    @NotBlank(message = "title should be provided either Mr/Mrs/Miss")
    private Title title;

    @NotBlank(message = "Gender should be provided")
    private Gender gender;

    @Enumerated(EnumType.STRING)
    @NotBlank(message = "Employment type should be provided")
    private EmploymentType type;

    @NotBlank(message = "Employment status should be provided")
    private EmploymentStatus employmentStatus;

    @NotBlank(message = "Martial status should be provided")
    private MaritalStatus maritalStatus;

    @NotBlank(message = "Email should be provided")
    @Email(message = "A valid email should be provided")
    private String email;

//    @Min(value = 1, message = "A valid group should be provided")
//    private Long groupId;

    @NotBlank(message = "Employee number should be provided")
    private String nationalId;

    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "dd/MM/yyyy", locale = "en_ZW", timezone = "Africa/Harare")
    private LocalDate dateOfBirth;

    @NotBlank(message = "Phone number should be provided")
    private String phoneNumber;

    @NotBlank(message = "Address should be provided")
    private String address;

    @NotBlank(message = "Joining date should be provided")
    private LocalDate joiningDate;

    @NotBlank(message = "Nationality should be provided")
    private String nationality;

    @NotBlank(message = "Department should be provided")
    private Long department;

    @NotBlank(message = "Base salary should be provided")
    private Long baseSalary;

    @NotBlank(message = "Sub Department should be provided")
    private Long subDepartment;

    private Long applicant;

    @NotBlank(message = "Section should be provided")
    private Long section;

    @NotBlank(message = "Designation should be provided")
    private Long position;

    private String religion;

    private String driverLicenseNumber;
}
 