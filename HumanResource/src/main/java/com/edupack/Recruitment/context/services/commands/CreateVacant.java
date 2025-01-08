package com.edupack.Recruitment.context.services.commands;

import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.Data;

import jakarta.validation.constraints.NotBlank;
import java.util.Date;

/**
 * @author knowhow
 * @Project IntelliJ IDEA
 * @Package com.edupack.Recruitment.context.com.edupack.projects.services.commands
 * @Date 15/11/2022
 */
@Data
public class CreateVacant {
    /* Created by knowhow on 15/11/2022 */

    @JsonIgnore
    private long id;

    @NotBlank(message = "Title/Designation should be provided")
    private long designation;

    @NotBlank(message = "Job category should be provided")
    private long category;

    @NotBlank(message = "Department should be provided")
    private long subDepartment;

    @NotBlank(message = "Opening date should be provided")
    private Date opening_date;

    @NotBlank(message = "Closing Date should be provided")
    private Date closing_date;

    @NotBlank(message = "Description should be provided")
    private String description;

    private Boolean depart_request;

    @NotBlank(message = "Required number should be provided")
    private Integer required;

}
 