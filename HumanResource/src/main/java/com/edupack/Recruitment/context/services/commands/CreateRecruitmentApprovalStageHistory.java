package com.edupack.Recruitment.context.services.commands;

import com.edupack.Recruitment.context.Models.RecruitmentJobVacant;
import com.edupack.commons.jpa.commands.CreateApprovalStageHistory;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

/**
 * @Author : Knowleldge Kwaramba
 * @Project : edupack-backend
 * @Package : com.edupack.Recruitment.context.services.commands
 * @DATE : 02/11/2025
 */

@Data
public class CreateRecruitmentApprovalStageHistory extends CreateApprovalStageHistory {

    @NotBlank(message = "Recruitment stage is required")
    private Long stage;

    @NotBlank(message = "Recruitment applicant is required")
    private Long applicant;

    @NotBlank(message = "Recruitment approver is required")
    private Long approver;

    @NotBlank(message = "Recruitment vacant applied for is required")
    private Long vacant;

}
