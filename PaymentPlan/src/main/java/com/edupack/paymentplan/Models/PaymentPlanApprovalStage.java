package com.edupack.paymentplan.Models;

import com.edupack.admission.Models.AdmissionStage;
import com.edupack.admission.services.commands.CreateStageCommand;
import com.edupack.commons.jpa.Stages;
import lombok.Getter;
import lombok.Setter;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import jakarta.persistence.*;

/**
 * @author knowhow
 * @Project IntelliJ IDEA
 * @Package com.edupack.paymentplan.Models
 * @Date 22/7/2023
 */
@Getter
@Setter
@EntityListeners(AuditingEntityListener.class)
@Entity
public class PaymentPlanApprovalStage extends Stages {
    /* Created by knowhow on 22/7/2023 */

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    public static PaymentPlanApprovalStage fromCommand(CreateStageCommand createStageCommand){
        if (createStageCommand == null) {
            return null;
        }

        PaymentPlanApprovalStage paymentPlanApprovalStage = new PaymentPlanApprovalStage();
        paymentPlanApprovalStage.update(createStageCommand);

        return paymentPlanApprovalStage;
    }

    public void update(CreateStageCommand updateStageCommand) {
        this.setName(updateStageCommand.getName());
        this.setPriority(updateStageCommand.getPriority());
        this.setEnabled(updateStageCommand.getEnabled());
    }
}
 