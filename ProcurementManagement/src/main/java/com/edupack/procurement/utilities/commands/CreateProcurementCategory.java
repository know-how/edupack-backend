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
public class CreateProcurementCategory {
    /* Created by knowhow on 17/11/2022 */

    @JsonIgnore
    private long id;

    @NotBlank(message = "Category type should be provided")
    private String type;

    @NotBlank(message = "Category type should be provided")
    private String description;

    @NotBlank(message = "Category threshold should be provided")
    private Double threshold;
}
 