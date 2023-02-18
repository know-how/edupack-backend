package com.edupack.hr.context.services.Create;

import com.edupack.hr.context.models.HumanResourceDepartment;
import com.edupack.hr.context.models.HumanResourceEmployee;
import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.Data;

import javax.persistence.OneToMany;
import javax.validation.constraints.NotBlank;
import java.util.List;

/**
 * @author knowhow
 * @Project IntelliJ IDEA
 * @Package com.edupack.hr.com.edupack.settings.Services.Create
 * @Date 8/11/2022
 */
@Data
public class SubDepartmentCommand {
    /* Created by knowhow on 8/11/2022 */

    @JsonIgnore
    private long id;

    @NotBlank(message = "Sub Department name should be provided")
    private String name;

    @NotBlank(message = "Sub Department code should be provided")
    private String code;

    @NotBlank(message = "Sub Department name should be provided")
    private long department;

    private String description;
}
 