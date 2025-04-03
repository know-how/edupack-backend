package com.edupack.admission.Models;

import com.edupack.commons.jpa.Models.BaseEntity;
import com.edupack.Hr.context.Models.HumanResourceEmployee;
import com.edupack.admission.services.commands.CreateStageApprover;
import lombok.Getter;
import lombok.Setter;

import jakarta.persistence.*;
import java.util.List;

/**
 * @author knowhow
 * @Project IntelliJ IDEA
 * @Package com.edupack.hr.com.edupack.settings.com.edupack.projects.Models
 * @Date 9/11/2022
 */
@Getter
@Setter
@Entity
public class AdmissionStageApprover  extends BaseEntity {
    /* Created by knowhow on 9/11/2022 */

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    private AdmissionStage stage;

    @OneToMany
    private List<HumanResourceEmployee> employee;

    public static AdmissionStageApprover fromCommand(CreateStageApprover createStageApprover){
        if (createStageApprover == null) {
            return null;
        }
        AdmissionStageApprover admissionStageApprover = new AdmissionStageApprover();

        return admissionStageApprover;
    }

    public void update(CreateStageApprover updateStageApproverCommand){
//        this.setStage(updateStageApproverCommand.getStage());
//        this.setPriority(updateStageApproverCommand.get());
    }
}
 