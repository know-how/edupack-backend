package com.edupack.internalaudit.services.commands;

import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.Data;

import jakarta.validation.constraints.NotBlank;

/**
 * @author knowhow
 * @Project edupack-backend
 * @Package com.edupack.internalaudit.services.commands
 * @Date 29/09/2023
 */
@Data
public class CreateInternalAudit {
    @JsonIgnore
    private Long id;

    @NotBlank(message = "Module should be provided")
    private String module;

    @NotBlank(message = "Url should be provided")
    private String url;

    @NotBlank(message = "Action should be provided")
    private String action;

    @NotBlank(message = "Employee name should be provided")
    private String employeeName;

    private String oldData;
    private String newData;
}
