package com.edupack.procurement.orders.models;

import com.edupack.procurement.utilities.Entity.Approver;

import jakarta.persistence.*;

/**
 * @author knowhow
 * @Project IntelliJ IDEA
 * @Package com.edupack.hr.com.edupack.settings.com.edupack.projects.Models
 * @Date 9/11/2022
 */
@Entity
public class ProcurementOrderApprover extends Approver {
    /* Created by knowhow on 9/11/2022 */

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne
    private ProcurementOrderStage stage;
}
 