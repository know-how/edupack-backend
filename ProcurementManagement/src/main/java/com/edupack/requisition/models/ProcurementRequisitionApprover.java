package com.edupack.requisition.models;

import com.edupack.common.Entity.Approver;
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
public class ProcurementRequisitionApprover extends Approver {
    /* Created by knowhow on 9/11/2022 */

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    private ProcurementRequisitionStage stage;
}
 