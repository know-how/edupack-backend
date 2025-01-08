package com.edupack.procurement.requisition.Models;

import com.edupack.commons.jpa.Stages;
import com.edupack.commons.jpa.commands.CreateStage;
import lombok.Getter;
import lombok.Setter;

import jakarta.persistence.*;

/**
 * @author knowhow
 * @Project IntelliJ IDEA
 * @Package com.edupack.hr.com.edupack.settings.com.edupack.projects.Models
 * @Date 9/11/2022
 */
@Getter
@Setter
@Entity
//@Table(name = "procurementRequisitionStage")
public class ProcurementRequisitionStage extends Stages {
    /* Created by knowhow on 9/11/2022 */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    public static ProcurementRequisitionStage fromCommand(CreateStage createStage){
        if(createStage == null){
            return null;
        }
        ProcurementRequisitionStage procurementRequisitionStage = new ProcurementRequisitionStage();
        procurementRequisitionStage.update(createStage);
        return procurementRequisitionStage;
    }

    public void update(CreateStage createStage){
        this.setName(createStage.getName());
        this.setEnabled(true);
        this.setPriority(0);
    }
}
 