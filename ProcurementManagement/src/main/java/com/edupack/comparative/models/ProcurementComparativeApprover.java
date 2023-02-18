package com.edupack.comparative.models;

import com.edupack.common.Entity.Approver;
import lombok.Data;
import lombok.Getter;
import lombok.Setter;

import javax.persistence.*;
import java.util.Set;

/**
 * @author knowhow
 * @Project IntelliJ IDEA
 * @Package com.edupack.hr.com.edupack.settings.Models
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
 