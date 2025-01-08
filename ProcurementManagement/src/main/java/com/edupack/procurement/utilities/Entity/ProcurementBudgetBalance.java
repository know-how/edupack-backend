package com.edupack.procurement.utilities.Entity;

import com.edupack.procurement.utilities.commands.CreateBudgetBalance;
import com.edupack.commons.jpa.BaseEntity;
import com.edupack.Hr.context.Models.HumanResourceDepartment;

import jakarta.persistence.*;
import java.math.BigDecimal;

/**
 * @author knowhow
 * @Project IntelliJ IDEA
 * @Package com.edupack.procurement.common.Entity
 * @Date 17/11/2022
 */
//@Getter
//@Setter
@Entity
public class ProcurementBudgetBalance  extends BaseEntity {
    /* Created by knowhow on 17/11/2022 */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private long id;

    @OneToOne
    private HumanResourceDepartment department;

    private BigDecimal balance;

    public static ProcurementBudgetBalance fromCommand(CreateBudgetBalance createBalance){
        if (createBalance == null) {
            return null;
        }
        ProcurementBudgetBalance procurementBudgetBalance = new ProcurementBudgetBalance();
        procurementBudgetBalance.update(createBalance);
        return procurementBudgetBalance;
    }

    public void update(CreateBudgetBalance createBalance) {
        this.setBalance(createBalance.getBalance());
    }

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public HumanResourceDepartment getDepartment() {
        return department;
    }

    public void setDepartment(HumanResourceDepartment department) {
        this.department = department;
    }

    public BigDecimal getBalance() {
        return balance;
    }

    public void setBalance(BigDecimal balance) {
        this.balance = balance;
    }
}
 