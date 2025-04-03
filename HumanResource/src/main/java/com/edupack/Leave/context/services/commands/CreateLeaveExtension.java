package com.edupack.Leave.context.services.commands;

import com.edupack.Leave.context.Models.HumanResourceLeaveApplication;
import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.OneToOne;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

/**
 * @author knowhow
 * @Project edupack-backend
 * @Package com.edupack.Leave.context.services.commands
 * @Date 20/09/2023
 */
@Data
public class CreateLeaveExtension {
    @JsonIgnore
    private Long id;

    @NotBlank(message = "Original leave application required")
    private Long originalLeaveId;

    @NotBlank(message = "Reason for extension required required")
    private String reason;

    @NotBlank(message = "Requested days for extension required required")
    private Integer extensionDays;

    private String supportingDocumentation;
}
