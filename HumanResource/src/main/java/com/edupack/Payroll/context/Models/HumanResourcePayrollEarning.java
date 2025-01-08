package com.edupack.Payroll.context.Models;

import com.edupack.Payroll.context.services.commands.CreatePayrollEarning;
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
public class HumanResourcePayrollEarning extends BaseEntity {
    @Id
    @GeneratedValue(strategy=GenerationType.IDENTITY)
    private Long id;

    private String name;

    private Double percentage;

    public static HumanResourcePayrollEarning fromCommand(CreatePayrollEarning createPayrollEarning){
        if (createPayrollEarning == null){
            return null;
        }
        HumanResourcePayrollEarning humanResourcePayrollEarning = new HumanResourcePayrollEarning();
        humanResourcePayrollEarning.update(createPayrollEarning);
        return humanResourcePayrollEarning;
    }

    public void update(CreatePayrollEarning updateEarnings){
        this.setName(updateEarnings.getName());
        this.setPercentage(updateEarnings.getPercentage());
    }
}
