package com.edupack.procurement.utilities.Entity;

import com.edupack.procurement.utilities.commands.CreateAllocationLedger;
import com.edupack.commons.jpa.BaseEntity;
import com.edupack.Hr.context.Models.HumanResourceDepartment;
import com.edupack.Hr.context.Models.HumanResourceEmployee;
import com.edupack.parameters.currency.context.Currency;
import com.edupack.procurement.requisition.Models.ProcurementRequisition;
import lombok.Getter;
import lombok.Setter;

import jakarta.persistence.*;
import java.math.BigDecimal;

/**
 * @author knowhow
 * @Project IntelliJ IDEA
 * @Package com.edupack.procurement.common.Entity
 * @Date 17/11/2022
 */
@Getter
@Setter
@Entity
public class ProcurementBudgetAllocationLedger extends BaseEntity {
    /* Created by knowhow on 17/11/2022 */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private long id;

    @OneToOne
    private HumanResourceDepartment department;

    @OneToOne
    private HumanResourceEmployee allocator;

    @OneToOne
    private ProcurementRequisition requisition;

    @OneToOne
    private Currency currency;

    private BigDecimal credit;

    private BigDecimal debit;

    public static ProcurementBudgetAllocationLedger fromCommand(CreateAllocationLedger createAllocationLedger){
        if(createAllocationLedger == null){
            return null;
        }

        ProcurementBudgetAllocationLedger procurementBudgetAllocationLedger = new ProcurementBudgetAllocationLedger();
        procurementBudgetAllocationLedger.setCredit(procurementBudgetAllocationLedger.getCredit());
        return procurementBudgetAllocationLedger;
    }
}
 