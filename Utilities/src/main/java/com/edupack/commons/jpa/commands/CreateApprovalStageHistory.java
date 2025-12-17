package com.edupack.commons.jpa.commands;

import com.edupack.commons.enums.ApprovalStatus;
import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.MappedSuperclass;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * @Author : Knowleldge Kwaramba
 * @Project : edupack-backend
 * @Package : com.edupack.commons.jpa.commands
 * @DATE : 01/24/2025
 */

@Data
public class CreateApprovalStageHistory {
    @JsonIgnore
    private Long id;

    @NotBlank(message = "Approval status is required")
    @Enumerated(EnumType.STRING)
    private ApprovalStatus outcome;

    private String comment;
}
