package com.edupack.Recruitment.context.services.commands;

import com.edupack.Recruitment.context.models.RecruitmentJobCategory;
import com.edupack.hr.context.models.HumanResourceSubDepartment;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.Data;

import javax.persistence.FetchType;
import javax.persistence.ManyToOne;
import javax.persistence.Temporal;
import javax.persistence.TemporalType;
import javax.validation.constraints.NotBlank;
import java.util.Date;

/**
 * @author knowhow
 * @Project IntelliJ IDEA
 * @Package com.edupack.Recruitment.context.services.commands
 * @Date 15/11/2022
 */
@Data
public class CreateVacant {
    /* Created by knowhow on 15/11/2022 */

    @JsonIgnore
    private Long id;

    @NotBlank(message = "Department should be provided")
    private long subDepartment;

    @NotBlank(message = "Job category should be provided")
    private long category;

    @NotBlank(message = "Opening date should be provided")
    private Date openning_date;

    @NotBlank(message = "Closing Date should be provided")
    private Date closing_date;

    @NotBlank(message = "Title should be provided")
    private String title;

    @NotBlank(message = "Description should be provided")
    private String description;
}
 