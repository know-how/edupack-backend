package com.edupack.billing.services.commands;

import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.Data;

import jakarta.validation.constraints.NotBlank;

/**
 * @author knowhow
 * @Project IntelliJ IDEA
 * @Package com.edupack.billing.com.edupack.projects.services.commands
 * @Date 13/5/2023
 */
@Data
public class CreateBillingService {
    /* Created by knowhow on 13/5/2023 */

    @JsonIgnore
    private Long id;

    @NotBlank(message = "Title should be provided")
    private String title;

    @NotBlank(message = "Description should be provided")
    private String description;

    @NotBlank(message = "Please Select if billable")
    private Boolean billable;

    @NotBlank(message = "Please Select if status")
    private Boolean status;

    @NotBlank(message = "Please Select if taxable")
    private Boolean taxable;

    @NotBlank(message = "Please its weight")
    private int weight;
}
 