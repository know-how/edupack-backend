package com.edupack.admission.services.commands;

import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.Data;

import jakarta.persistence.Column;
import jakarta.validation.constraints.NotBlank;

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
    private Long id;

    @NotBlank(message = "Stage name should be provided")
    private String name;

    private Boolean  enabled;

    private Integer priority;

    private String description;

    private String stageType;

    private Boolean isFinal;
}
 