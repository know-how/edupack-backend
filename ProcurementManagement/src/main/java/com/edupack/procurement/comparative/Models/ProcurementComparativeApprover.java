package com.edupack.procurement.comparative.Models;

import com.edupack.procurement.utilities.Entity.Approver;
import lombok.Data;

import jakarta.persistence.*;

/**
 * @author knowhow
 * @Project IntelliJ IDEA
 * @Package com.edupack.hr.com.edupack.settings.com.edupack.projects.Models
 * @Date 9/11/2022
 */
@Data
@Entity
public class ProcurementComparativeApprover extends Approver {
    /* Created by knowhow on 9/11/2022 */

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
//    @JoinColumn(name="stage_id")
    private ProcurementComparativeStage stage;

}
 