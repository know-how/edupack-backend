package com.edupack.feesmanagement.Models;

import com.edupack.commons.jpa.Models.BaseEntity;
import com.edupack.feesmanagement.services.commands.CreateFeeStructure;
import com.edupack.feesmanagement.services.commands.CreateFeeStructureItem;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

/**
 * @Author : Knowleldge Kwaramba
 * @Project : edupack-backend
 * @Package : com.edupack.feesmanagement.Models
 * @DATE : 10/26/2024
 */
@Entity
@Getter
@Setter
public class FeeStructureItem extends BaseEntity {

    @Column(precision = 19, scale = 4, nullable = false)
    private BigDecimal amount;

    // --- Relationships ---
    @ManyToOne(fetch = FetchType.LAZY)
    private FeeStructure feeStructure;

    @ManyToOne(fetch = FetchType.LAZY)
    private FeeItem feeItem;

    public static FeeStructureItem fromCommand(CreateFeeStructureItem createFeeStructureItem){
        if(createFeeStructureItem==null){
            return null;
        }
        FeeStructureItem feeStructureItem = new FeeStructureItem();
        feeStructureItem.update(createFeeStructureItem);
        return feeStructureItem;
    }

    public void update(CreateFeeStructureItem createFeeStructureItem){
        this.setAmount(createFeeStructureItem.getAmount());
    }
}
