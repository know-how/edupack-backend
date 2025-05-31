package com.edupack.Leave.context.Models;

import com.edupack.Hr.context.Models.HumanResourceEmployee;
import com.edupack.Recruitment.context.Models.RecruitmentApplicantApprovalStage;
import com.edupack.Recruitment.context.Models.RecruitmentApplicantDetail;
import com.edupack.Recruitment.context.Models.RecruitmentApprovalStageHistory;
import com.edupack.Recruitment.context.Models.RecruitmentJobVacant;
import com.edupack.commons.jpa.Models.BaseEntity;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

/**
 * @Author : Knowleldge Kwaramba
 * @Project : edupack-backend
 * @Package : com.edupack.Leave.context.Models
 * @DATE : 05/27/2025
 */
@Entity
@Setter
@Getter
public class HumanResourceLeaveTypeApplicantStage extends BaseEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    private HumanResourceLeaveApprovalStage stage;

    @ManyToOne
    private HumanResourceLeaveApplication application;

    @ManyToOne
    private HumanResourceLeaveType leave;

    @OneToMany
    private List<HumanResourceLeaveApprovalStageHistory> history;
}
