package com.edupack.admission.services.commands;

import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.Data;

import javax.validation.constraints.NotBlank;

/**
 * @author knowhow
 * @Project IntelliJ IDEA
 * @Package com.edupack.hr.com.edupack.settings.Services.commands.create
 * @Date 10/11/2022
 */
@Data
public class CreateStageCommand {
    /* Created by knowhow on 10/11/2022 */

    @JsonIgnore
    private long id;

    @NotBlank(message = "Stage name should be provided")
    private String name;

    @NotBlank(message = "Stage status should be provided")
    private Boolean  enabled;

    private final int priority;
}
 