package com.edupack.common.commands;

import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.Data;

import javax.persistence.Column;
import javax.validation.constraints.NotBlank;

/**
 * @author knowhow
 * @Project IntelliJ IDEA
 * @Package com.edupack.common.commands
 * @Date 17/11/2022
 */
@Data
public class CreateProcuremnetConfiguration {
    /* Created by knowhow on 17/11/2022 */

    @JsonIgnore
    private long id;

    @NotBlank(message = "Holding period should be provided")
    private int holding_period;
}
 