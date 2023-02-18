package com.edupack.common.commands;

import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.Data;

import javax.persistence.Column;
import javax.validation.constraints.Email;
import javax.validation.constraints.NotBlank;

/**
 * @author knowhow
 * @Project IntelliJ IDEA
 * @Package com.edupack.common.commands
 * @Date 17/11/2022
 */
@Data
public class CreateProcurementContact {
    /* Created by knowhow on 17/11/2022 */

    @JsonIgnore
    private long id;

    @NotBlank(message = "Email should be provided")
    @Email
    private String email;

    @NotBlank(message = "telephone should be provided")
    private String telephone;

    @NotBlank(message = "Mobile should be provided")
    private String mobile;
}
 