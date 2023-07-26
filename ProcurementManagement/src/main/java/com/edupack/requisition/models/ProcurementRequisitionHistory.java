package com.edupack.requisition.models;

import com.edupack.commons.jpa.BaseEntity;
import com.edupack.hr.context.models.HumanResourceEmployee;
import com.edupack.requisition.service.commads.CreateRequisition;
import com.edupack.requisition.service.commads.CreateRequisitionHistory;
import lombok.Getter;
import lombok.Setter;

import javax.persistence.*;

/**
 * @author knowhow
 * @Project IntelliJ IDEA
 * @Package com.edupack.hr.com.edupack.settings.com.edupack.projects.Models
 * @Date 9/11/2022
 */
@Entity
@Getter
@Setter
public class ProcurementRequisitionHistory extends BaseEntity {
    /* Created by knowhow on 9/11/2022 */

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    private ProcurementRequisition requisition;

    @OneToOne
    private HumanResourceEmployee approver;

    private String comment;
    private String outcome;

    public static ProcurementRequisitionHistory fromCommand(CreateRequisitionHistory createRequisitionHistory){
        if(createRequisitionHistory == null){
            return null;
        }
        ProcurementRequisitionHistory procurementRequisitionHistory = new ProcurementRequisitionHistory();
        procurementRequisitionHistory.setComment(createRequisitionHistory.getComment());
        procurementRequisitionHistory.setOutcome(createRequisitionHistory.getOutcome());
        return procurementRequisitionHistory;
    }
}
 