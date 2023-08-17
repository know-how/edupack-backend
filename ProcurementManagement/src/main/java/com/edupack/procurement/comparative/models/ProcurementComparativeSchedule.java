package com.edupack.procurement.comparative.models;

import com.edupack.commons.jpa.BaseEntity;
import com.edupack.procurement.rfq.Models.ProcurementRfqHeader;
import com.edupack.supplier.Models.Supplier;
import lombok.Getter;
import lombok.Setter;

import javax.persistence.*;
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

    private Double amount_quoted;

    @OneToOne
    private ProcurementRfqHeader header;

    @ManyToOne
    private ProcurementComparativeStage stage;

    @OneToMany
    private List<Supplier> supplier;

    private String quote_validity;
    private String payment_terms;
    private String delivery_period;
    private String has_SPECS;
    private Boolean has_TAX;
    private Boolean has_PRAZ;
    private Boolean has_VAT;
}
 