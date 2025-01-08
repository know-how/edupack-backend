package com.edupack.procurement.comparative.Models;

import com.edupack.commons.jpa.Stages;
import com.edupack.commons.jpa.commands.CreateStage;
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
@Entity
@Getter
@Setter
public class ProcurementComparativeStage extends Stages {
    /* Created by knowhow on 9/11/2022 */

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToMany(mappedBy = "stage")
    private List<ProcurementComparativeApprover> approvers;

    public static ProcurementComparativeStage fromCommand(CreateStage createStage){
        if(createStage == null){
            return null;
        }
        ProcurementComparativeStage procurementComparativeStage = new ProcurementComparativeStage();
        procurementComparativeStage.update(createStage);
        return procurementComparativeStage;
    }

    public void update(CreateStage createStage){
        this.setName(createStage.getName());
        this.setEnabled(true);
        this.setPriority(0);
    }
}
 