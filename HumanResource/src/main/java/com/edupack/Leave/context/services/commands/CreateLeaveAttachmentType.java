package com.edupack.Leave.context.services.commands;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

/**
 * @Author : Knowleldge Kwaramba
 * @Project : edupack-backend
 * @Package : com.edupack.Leave.context.services.commands
 * @DATE : 05/22/2025
 */
@Data
public class CreateLeaveAttachmentType {
    @JsonIgnore
    private Long id;

    @NotBlank(message = "Attachment name should be provided")
    private String documentName;

    @NotBlank(message = "Attachment mandatory should be provided")
    private Boolean required;
}
