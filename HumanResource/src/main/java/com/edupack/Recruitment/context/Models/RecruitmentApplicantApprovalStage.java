package com.edupack.Recruitment.context.Models;

import com.edupack.commons.jpa.Models.Stages;
import com.edupack.commons.jpa.commands.CreateStage;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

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

    @Column(length = 500)
    private String description;

    @OneToMany(mappedBy = "stage")
    private List<RecruitmentApplicantStageApprover> approvers;

    public static RecruitmentApplicantApprovalStage fromCommand(CreateStage createStage) {
        if (createStage == null) {
            return null;
        }
        RecruitmentApplicantApprovalStage stage = new RecruitmentApplicantApprovalStage();
        stage.update(createStage);
        return stage;
    }

    public void update(CreateStage command) {
        this.setName(command.getName());
        if (command.getDescription() != null) {
            this.setDescription(command.getDescription().trim());
        }
    }
}
