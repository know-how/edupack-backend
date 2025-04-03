package com.edupack.paymentplan.Models;

import com.edupack.admission.services.commands.CreateStageApprover;
import com.edupack.commons.jpa.Models.BaseEntity;
import com.edupack.Hr.context.Models.HumanResourceEmployee;
import lombok.Getter;
import lombok.Setter;

import jakarta.persistence.*;
import java.util.List;

/**
 * @author knowhow
 * @Project IntelliJ IDEA
 * @Package com.edupack.paymentplan.Models
 * @Date 22/7/2023
 */
@Getter
@Setter
@Entity
public class PaymentPlanApprover extends BaseEntity {
    /* Created by knowhow on 22/7/2023 */

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    private PaymentPlanApprovalStage stage;

    @OneToMany
    private List<HumanResourceEmployee> employee;

    public static PaymentPlanApprover fromCommand(CreateStageApprover createStageApprover){
        if (createStageApprover == null) {
            return null;
        }

        return new PaymentPlanApprover();
    }
}
 