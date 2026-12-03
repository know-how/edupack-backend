package com.edupack.Payroll.context.Models;

import com.edupack.Payroll.context.services.commands.CreateTaxBracket;
import com.edupack.commons.jpa.Models.BaseEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import lombok.*;

import java.math.BigDecimal;

/**
 * @Author : Knowleldge Kwaramba
 * @Project : edupack-backend
 * @Package : com.edupack.Payroll.context.Models
 * @DATE : 01/22/2025
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Entity
public class HumanResourcePayrollTaxBracket extends BaseEntity {

    private String taxType;

    @Column(precision = 19, scale = 4)
    private BigDecimal minimumIncome;

    @Column(precision = 19, scale = 4)
    private BigDecimal maximumIncome;
    private Double taxRate;

    public static HumanResourcePayrollTaxBracket fromCommand(CreateTaxBracket createTaxBracket) {
        if(createTaxBracket == null){
            return null;
        }
        HumanResourcePayrollTaxBracket taxBracket = new HumanResourcePayrollTaxBracket();
        taxBracket.update(createTaxBracket);
        return taxBracket;
    }

    public void update(CreateTaxBracket createTaxBracket) {
        this.setTaxType(createTaxBracket.getTaxType());
        this.setMinimumIncome(createTaxBracket.getMinimumIncome());
        this.setMaximumIncome(createTaxBracket.getMaximumIncome());
        this.setTaxRate(createTaxBracket.getTaxRate());
    }
}
