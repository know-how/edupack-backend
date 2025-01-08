package com.edupack.procurement.orders.models;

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
 * @Project IntelliJ IDEA
 * @Package com.edupack.hr.com.edupack.settings.com.edupack.projects.Models
 * @Date 9/11/2022
 */
@Getter
@Setter
@Entity
public class ProcurementOrderStage extends Stages {
    /* Created by knowhow on 9/11/2022 */

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    public static ProcurementOrderStage fromCommand(CreateStage createStage){
        if(createStage == null){
            return null;
        }
        ProcurementOrderStage procurementOrderStage = new ProcurementOrderStage();
        procurementOrderStage.update(createStage);
        return procurementOrderStage;
    }

    public void update(CreateStage createStage){
        this.setName(createStage.getName());
        this.setEnabled(true);
        this.setPriority(0);
    }
}
 