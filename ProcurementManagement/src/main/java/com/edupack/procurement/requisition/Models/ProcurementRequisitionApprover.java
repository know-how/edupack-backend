package com.edupack.procurement.requisition.Models;

import com.edupack.commons.jpa.commands.CreateApprover;
import com.edupack.procurement.utilities.Entity.Approver;
import lombok.Getter;
import lombok.Setter;

import jakarta.persistence.*;

/**
 * @author knowhow
 * @Project IntelliJ IDEA
 * @Package com.edupack.hr.com.edupack.settings.com.edupack.projects.Models
 * @Date 9/11/2022
 */
@Entity
@Getter
@Setter
public class ProcurementRequisitionApprover extends Approver {
    /* Created by knowhow on 9/11/2022 */

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    private ProcurementRequisitionStage stage;

    public  static ProcurementRequisitionApprover fromCommand(CreateApprover createApprover){
        if(createApprover == null){
            return  null;
        }

        return new ProcurementRequisitionApprover();
    }

}
 