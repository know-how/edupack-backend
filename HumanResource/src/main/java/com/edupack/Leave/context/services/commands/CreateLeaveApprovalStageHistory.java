package com.edupack.Leave.context.services.commands;

import com.edupack.commons.jpa.commands.CreateApprovalStageHistory;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

/**
 * @Author : Knowleldge Kwaramba
 * @Project : edupack-backend
 * @Package : com.edupack.Leave.context.services.commands
 * @DATE : 05/27/2025
 */
@Data
public class CreateLeaveApprovalStageHistory extends CreateApprovalStageHistory {
    @NotBlank(message = "Leave stage is required")
    private Long stage;

    @NotBlank(message = "Leave applicant is required")
    private Long applicant;

    @NotBlank(message = "Leave approver is required")
    private Long approver;

    @NotBlank(message = "Leave vacant applied for is required")
    private Long leave;
}
