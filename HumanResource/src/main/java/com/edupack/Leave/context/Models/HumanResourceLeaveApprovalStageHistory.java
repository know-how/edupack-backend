package com.edupack.Leave.context.Models;

import com.edupack.Leave.context.services.commands.CreateLeaveApprovalStageHistory;
import com.edupack.Recruitment.context.Models.RecruitmentApplicantStageApprover;
import com.edupack.Recruitment.context.Models.RecruitmentApprovalStageHistory;
import com.edupack.Recruitment.context.Models.RecruitmentJobVacant;
import com.edupack.Recruitment.context.services.commands.CreateRecruitmentApprovalStageHistory;
import com.edupack.commons.enums.ApprovalStatus;
import com.edupack.commons.jpa.Models.ApprovalStageHistory;
import com.edupack.commons.jpa.Models.BaseEntity;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

/**
 * @Author : Knowleldge Kwaramba
 * @Project : edupack-backend
 * @Package : com.edupack.Leave.context.Models
 * @DATE : 01/24/2025
 */
@Entity
@Getter
@Setter
public class HumanResourceLeaveApprovalStageHistory extends ApprovalStageHistory {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    HumanResourceLeaveApplication leaveApplication;

    @OneToOne
    HumanResourceLeaveApprovalStage leaveApprovalStage;

    @ManyToOne
    private HumanResourceLeaveType leaveType;

    @ManyToOne
    private HumanResourceLeaveStageApprover stageApprover;



    public static HumanResourceLeaveApprovalStageHistory fromCommand(CreateLeaveApprovalStageHistory createLeaveApprovalStageHistory) {
        if (createLeaveApprovalStageHistory == null){
            return null;
        }
        HumanResourceLeaveApprovalStageHistory humanResourceLeaveApprovalStageHistory = new HumanResourceLeaveApprovalStageHistory();
        humanResourceLeaveApprovalStageHistory.update(createLeaveApprovalStageHistory);
        return humanResourceLeaveApprovalStageHistory;
    }

    public void update(CreateLeaveApprovalStageHistory createLeaveApprovalStageHistory) {
        this.setComment(createLeaveApprovalStageHistory.getComment());
        this.setOutcome(createLeaveApprovalStageHistory.getOutcome());
    }

}
