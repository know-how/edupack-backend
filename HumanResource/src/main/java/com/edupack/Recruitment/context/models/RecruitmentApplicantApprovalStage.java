package com.edupack.Recruitment.context.models;

import com.edupack.commons.jpa.Stages;
import com.edupack.commons.jpa.commands.CreateStage;
import lombok.Getter;
import lombok.Setter;

import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;

/**
 * @author knowhow
 * @Project IntelliJ IDEA
 * @Package com.edupack.Recruitment.context.models
 * @Date 5/3/2023
 */
@Entity
@Getter
@Setter
public class RecruitmentApplicantApprovalStage extends Stages {
    /* Created by knowhow on 5/3/2023 */

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    public static RecruitmentApplicantApprovalStage fromCommand(CreateStage createStage){
        if(createStage == null){
            return null;
        }
        RecruitmentApplicantApprovalStage recruitmentApplicantApprovalStage = new RecruitmentApplicantApprovalStage();
        recruitmentApplicantApprovalStage.update(createStage);
        return recruitmentApplicantApprovalStage;
    }

    public void update(CreateStage updateStage){
        this.setName(updateStage.getName());
        this.setEnabled(true);
        this.setPriority(0);
    }
}
 