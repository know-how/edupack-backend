package com.edupack.Leave.context.Models;

import com.edupack.Recruitment.context.Models.RecruitmentApplicantApprovalStage;
import lombok.Getter;
import lombok.Setter;

import javax.persistence.*;

@Entity
@Getter
@Setter
public class HumanResourcesLeaveStageApprover {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    private HumanResourceLeaveApprovalStage stage;
}
