package com.edupack.hr.context.services.Create;

import com.edupack.hr.context.models.Gender;
import com.edupack.hr.context.models.HumanResourceEmployee;
import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.Data;

import javax.persistence.*;
import javax.validation.constraints.NotBlank;

/**
 * @author knowhow
 * @Project IntelliJ IDEA
 * @Package com.edupack.hr.context.services.Create
 * @Date 15/11/2022
 */

@Data
public class CreateEmployeeDependant {
    /* Created by knowhow on 15/11/2022 */
    @JsonIgnore
    private long id;

    @NotBlank(message = "Dependant should belong to employee")
    private long employee;

    @NotBlank(message = "Dependant fullname should be provided")
    private String fullname;

    @NotBlank(message = "Dependant gender should be provided")
    private Gender gender;

    @NotBlank(message = "Dependant national id should be provided")
    private String nationalId;

    @NotBlank(message = "Dependant Relationship to the employee should be provided")
    private String relationship;
}
 