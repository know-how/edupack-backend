package com.edupack.Recruitment.context.Models;

import com.edupack.commons.jpa.Models.BaseEntity;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

/**
 * @Author : Knowleldge Kwaramba
 * @Project : edupack-backend
 * @Package : com.edupack.Recruitment.context.Models
 * @DATE : 03/18/2025
 */
@Entity
@Getter
@Setter
public class RecruitmentApplicantJobVacantStage extends BaseEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    private RecruitmentApplicantApprovalStage stage;

    @ManyToOne
    private RecruitmentApplicantDetail applicantDetail;

    @ManyToOne
    private RecruitmentJobVacant vacant;

    @OneToMany
    private List<RecruitmentApprovalStageHistory> history;

}
