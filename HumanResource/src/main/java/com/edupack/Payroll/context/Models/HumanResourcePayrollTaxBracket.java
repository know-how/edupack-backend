package com.edupack.Payroll.context.Models;

import com.edupack.Payroll.context.services.commands.CreateTaxBracket;
import com.edupack.commons.jpa.Models.BaseEntity;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import lombok.*;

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
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String taxType;
    private Double minimumIncome;
    private Double maximumIncome;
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
