package com.edupack.procurement.utilities.commands;

import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.Data;

import jakarta.validation.constraints.NotBlank;

/**
 * @author knowhow
 * @Project IntelliJ IDEA
 * @Package com.edupack.procurement.common.commands
 * @Date 17/11/2022
 */
@Data
public class CreateUnit {
    /* Created by knowhow on 17/11/2022 */

    @JsonIgnore
    private Long id;

    @NotBlank(message = "Unit name should be provided")
    private String name;

    @NotBlank(message = "Unit description should be provided")
    private String description;
}
 