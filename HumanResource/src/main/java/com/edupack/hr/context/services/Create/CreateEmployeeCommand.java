package com.edupack.hr.context.services.Create;

import com.edupack.enums.Employee;
import com.edupack.enums.Gender;
import com.edupack.enums.MaritalStatus;
import com.edupack.enums.Title;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import javax.validation.constraints.Email;
import javax.validation.constraints.Min;
import javax.validation.constraints.NotBlank;
import java.util.Date;

/**
 * @author knowhow
 * @Project IntelliJ IDEA
 * @Package com.edupack.hr.com.edupack.settings.Services.Create
 * @Date 8/11/2022
 */

@Data
public class CreateEmployeeCommand {
    /* Created by knowhow on 8/11/2022 */

    @NotBlank(message = "First name should be provided")
    private String firstName;

    @NotBlank(message = "Last name should be provided")
    private String lastName;

    @NotBlank(message = "Employee number should be provided")
    private String ecnumber;

    private String middlename;

    @NotBlank(message = "title should be provided either Mr/Mrs/Miss")
    private Title title;

    @NotBlank(message = "Gender should be provided")
    private Gender gender;

    @NotBlank(message = "Employment status should be provided")
    private Employee status;

    @NotBlank(message = "Martial status should be provided")
    private MaritalStatus maritalStatus;


    @NotBlank(message = "Email should be provided")
    @Email(message = "A valid email should be provided")
    private String email;

    @Min(value = 1, message = "A valid group should be provided")
    private long groupId;

    @NotBlank(message = "Employee number should be provided")
    private String nationalId;

    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "dd/MM/yyyy", locale = "en_ZW", timezone = "Africa/Harare")
    private Date dateOfBirth;

    @NotBlank(message = "Phone number should be provided")
    private String phoneNumber;

    @NotBlank(message = "Address should be provided")
    private String address;

    @NotBlank(message = "Joining date should be provided")
    private Date joiningDate;

    @NotBlank(message = "Nationality should be provided")
    private String nationality;

    @NotBlank(message = "Department should be provided")
    private long department;

    @NotBlank(message = "Sub Department should be provided")
    private long subDepartment;

    @NotBlank(message = "Section should be provided")
    private long section;

    @NotBlank(message = "Designation should be provided")
    private long position;

    private String religion;

    private String driverLicenseNumber;
}
 