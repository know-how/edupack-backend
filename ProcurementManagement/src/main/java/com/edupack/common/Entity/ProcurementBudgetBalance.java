package com.edupack.common.Entity;

import com.edupack.common.commands.CreateBudgetBalance;
import com.edupack.commons.jpa.BaseEntity;
import com.edupack.hr.context.models.HumanResourceDepartment;
import com.edupack.hr.context.models.HumanResourceSubDepartment;
import lombok.Getter;
import lombok.Setter;

import javax.persistence.*;
import java.math.BigDecimal;

/**
 * @author knowhow
 * @Project IntelliJ IDEA
 * @Package com.edupack.common.Entity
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
 