package com.edupack.Recruitment.context.Models;

import com.edupack.commons.Entity.Approver;
import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.Getter;
import lombok.Setter;

import jakarta.persistence.*;

/**
 * @author knowhow
 * @Project IntelliJ IDEA
 * @Package com.edupack.Recruitment.context.models
 * @Date 5/3/2023
 */
@Entity
@Getter
@Setter
public class RecruitmentApplicantStageApprover extends Approver {
    /* Created by knowhow on 5/3/2023 */

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JsonIgnore
    private RecruitmentApplicantApprovalStage stage;
}
 