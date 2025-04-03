package com.edupack.Recruitment.context.Models;

import com.edupack.Recruitment.context.services.commands.CreateRecruitmentApprovalStageHistory;
import com.edupack.commons.jpa.Models.ApprovalStageHistory;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

/**
 * @Author : Knowleldge Kwaramba
 * @Project : edupack-backend
 * @Package : com.edupack.Recruitment.context.Models
 * @DATE : 02/11/2025
 */
@Entity
@Getter
@Setter
public class RecruitmentApprovalStageHistory extends ApprovalStageHistory {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    private RecruitmentApplicantApprovalStage stage;

    @ManyToOne
    private RecruitmentApplicantDetail applicant;

    @ManyToOne
    private RecruitmentJobVacant vacant;

    @ManyToOne
    private RecruitmentApplicantStageApprover stageApprover;

    public static RecruitmentApprovalStageHistory fromCommand(CreateRecruitmentApprovalStageHistory createApprovalStageHistory) {
        if (createApprovalStageHistory == null){
            return null;
        }
        RecruitmentApprovalStageHistory recruitmentApprovalStageHistory = new RecruitmentApprovalStageHistory();
        recruitmentApprovalStageHistory.update(createApprovalStageHistory);
        return recruitmentApprovalStageHistory;
    }

    public void update(CreateRecruitmentApprovalStageHistory createApprovalStageHistory) {
        this.setComment(createApprovalStageHistory.getComment());
        this.setOutcome(createApprovalStageHistory.getOutcome());
    }
}
