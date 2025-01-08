package com.edupack.procurement.comparative.Models;

import com.edupack.commons.jpa.BaseEntity;
import com.edupack.procurement.comparative.service.commads.CreateComparativeSchedule;
import com.edupack.procurement.rfq.Models.ProcurementRfqHeader;
import com.edupack.supplier.Models.Supplier;
import com.edupack.supplier.Models.SupplierQuotation;
import lombok.Getter;
import lombok.Setter;

import jakarta.persistence.*;
import java.util.List;

/**
 * @author knowhow
 * @Project IntelliJ IDEA
 * @Package com.edupack.procurement.comparative.models
 * @Date 15/8/2023
 */
@Entity
@Getter
@Setter
public class ProcurementComparativeSchedule extends BaseEntity {
    /* Created by knowhow on 15/8/2023 */

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne
    private ProcurementRfqHeader header;

    @ManyToOne
    private ProcurementComparativeStage stage;

    @OneToMany
    private List<SupplierQuotation> supplierQuotation;

    public static ProcurementComparativeSchedule fromCommand(CreateComparativeSchedule createComparativeSchedule){
        if (createComparativeSchedule == null){
            return null;
        }
        return new ProcurementComparativeSchedule();
    }

}
 