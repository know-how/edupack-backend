package com.edupack.hr.context.models;

import com.edupack.commons.jpa.BaseEntity;
import com.edupack.hr.context.services.Create.CreateEmployeeBankDetailes;
import com.edupack.parameters.bank.context.Bank;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.Where;

import javax.persistence.*;

/**
 * @author knowhow
 * @Project IntelliJ IDEA
 * @Package com.edupack.hr.com.edupack.settings.com.edupack.projects.Models
 * @Date 8/11/2022
 */

@Getter
@Setter
@Entity
//@Where(clause = "deleted=0")
public class HumanResourceEmployeeBank extends BaseEntity {
    /* Created by knowhow on 8/11/2022 */

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private long id;

    @ManyToOne(fetch = FetchType.LAZY)
    HumanResourceEmployee employee;

    @OneToOne(fetch = FetchType.LAZY)
    Bank bank;

    private String branch;

    private String accountName;
    private long accountNumber;

    public static HumanResourceEmployeeBank fromCommand(CreateEmployeeBankDetailes creatBank){
        if(creatBank == null){
            return null;
        }
        HumanResourceEmployeeBank humanResourceEmployeeBank = new HumanResourceEmployeeBank();
        humanResourceEmployeeBank.update(creatBank);
        return humanResourceEmployeeBank;
    }

    public void update(CreateEmployeeBankDetailes updateBank) {
        this.setAccountName(updateBank.getAccountName());
        this.setAccountNumber(updateBank.getAccountNumber());
        this.setBranch(updateBank.getBranch());
    }
}
 