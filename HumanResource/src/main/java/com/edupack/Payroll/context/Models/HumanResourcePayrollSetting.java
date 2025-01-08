package com.edupack.Payroll.context.Models;

import com.edupack.Payroll.context.services.commands.CreatePayrollSetting;
import com.edupack.commons.jpa.BaseEntity;
import lombok.Getter;
import lombok.Setter;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;

/**
 * @author knowhow
 * @Project edupack-backend
 * @Package com.edupack.Payroll.context.models
 * @Date 25/09/2023
 */
@Entity
@Getter
@Setter
public class HumanResourcePayrollSetting extends BaseEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String period;

    public static HumanResourcePayrollSetting fromCommand(CreatePayrollSetting createPayrollSetting){
        if (createPayrollSetting == null){
            return null;
        }
        HumanResourcePayrollSetting humanResourcePayrollSetting = new HumanResourcePayrollSetting();
        humanResourcePayrollSetting.update(createPayrollSetting);
        return humanResourcePayrollSetting;
    }

    public void update(CreatePayrollSetting updatePayrollSettings){
        this.setPeriod(updatePayrollSettings.getPeriod());
    }
}
