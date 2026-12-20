package com.edupack.Leave.context.Models;

import com.edupack.Hr.context.Models.HumanResourceEmployee;
import com.edupack.Leave.context.services.commands.CreateLeaveBalance;
import com.edupack.commons.jpa.Models.BaseEntity;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

/**
 * @author knowhow
 * @Project IntelliJ IDEA
 * @Package com.edupack.hr.com.edupack.settings.com.edupack.projects.Models
 * @Date 8/11/2022
 */
@Entity
@Getter
@Setter
public class HumanResourceLeaveBalance extends BaseEntity {
    /* Created by knowhow on 8/11/2022 */

    @ManyToOne
    private HumanResourceEmployee employee;

    @ManyToOne
    private HumanResourceLeaveType leaveType;

    private Integer balance;

    public static HumanResourceLeaveBalance fromCommand(CreateLeaveBalance createLeaveBalance) {
        if (createLeaveBalance == null) {
            return null;
        }
        HumanResourceLeaveBalance balance = new HumanResourceLeaveBalance();
        balance.update(createLeaveBalance);
        return balance;
    }

    public void update(CreateLeaveBalance updateLeaveBalance) {
        this.setBalance(updateLeaveBalance.getBalance());
    }
}
 