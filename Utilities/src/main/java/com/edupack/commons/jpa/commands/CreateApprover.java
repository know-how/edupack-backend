package com.edupack.commons.jpa.commands;

import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.Data;

import jakarta.validation.constraints.NotBlank;

/**
 * @author knowhow
 * @Project IntelliJ IDEA
 * @Package com.edupack.procurement.common.commands
 * @Date 16/11/2022
 */
@Data
public class CreateApprover {
    /* Created by knowhow on 16/11/2022 */

    @JsonIgnore
    private long id;

    @NotBlank(message = "Approver should be provided")
    private long approver;

    @NotBlank(message = "Stage should be provided")
    private long stage;
}
 