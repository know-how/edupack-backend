package com.edupack.Leave.context.Models;

import com.edupack.Recruitment.context.Models.RecruitmentApplicantApprovalStage;
import com.edupack.commons.jpa.BaseEntity;
import com.edupack.commons.jpa.Stages;
import com.edupack.commons.jpa.commands.CreateStage;
import lombok.Getter;
import lombok.Setter;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;

/**
 * @author knowhow
 * @Project edupack-backend
 * @Package com.edupack.Leave.context.Models
 * @Date 15/09/2023
 */
@Entity
@Getter
@Setter
public class HumanResourceLeaveApprovalStage extends Stages {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    public static HumanResourceLeaveApprovalStage fromCommand(CreateStage createStage){
        if(createStage == null){
            return null;
        }
        HumanResourceLeaveApprovalStage humanResourceLeaveApprovalStage = new HumanResourceLeaveApprovalStage();
        humanResourceLeaveApprovalStage.update(createStage);
        return humanResourceLeaveApprovalStage;
    }

    public void update(CreateStage updateStage){
        this.setName(updateStage.getName());
        this.setEnabled(true);
        this.setPriority(0);
    }
}
