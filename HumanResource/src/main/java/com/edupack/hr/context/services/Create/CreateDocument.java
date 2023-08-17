package com.edupack.hr.context.services.Create;

import com.edupack.hr.context.models.HumanResourceEmployee;
import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.Data;

import javax.persistence.FetchType;
import javax.persistence.ManyToOne;
import javax.validation.constraints.NotBlank;

/**
 * @author knowhow
 * @Project IntelliJ IDEA
 * @Package com.edupack.hr.context.com.edupack.projects.services.Create
 * @Date 15/11/2022
 */
@Data
public class CreateDocument {
    /* Created by knowhow on 15/11/2022 */
    @JsonIgnore
    private Long id;

    @NotBlank(message = "Employee file name eg Qualification should be provided")
    private String name;

    @NotBlank(message = "Employee file should be provided")
    private String file;

    @NotBlank(message = "Employee file description Should be provided eg cv/qualification/displinary")
    private String description;

    @NotBlank(message = "Document should belong to an employee")
    private long employee;
}
 