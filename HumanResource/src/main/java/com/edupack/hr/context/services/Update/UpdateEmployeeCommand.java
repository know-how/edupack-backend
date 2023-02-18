package com.edupack.hr.context.services.Update;

import com.edupack.hr.context.services.Create.CreateEmployeeCommand;
import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.Data;

import javax.validation.constraints.Email;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

/**
 * @author Knowhow
 * @created 21/09/2020 - 14:57
 * @project edupack-gateway
 */

@Data
public class UpdateEmployeeCommand  extends CreateEmployeeCommand {
    /* Created by knowhow on 8/11/2022 */

    @JsonIgnore
    @NotNull(message = "Currency ID should be provided")
    private Long id;

}

