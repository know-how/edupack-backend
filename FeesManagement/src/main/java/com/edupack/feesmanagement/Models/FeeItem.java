package com.edupack.feesmanagement.Models;

import com.edupack.commons.jpa.Models.BaseEntity;
import com.edupack.feesmanagement.services.commands.CreateFeeItem;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

/**
 * @Author : Knowleldge Kwaramba
 * @Project : edupack-backend
 * @Package : com.edupack.feesmanagement.Models
 * @DATE : 06/24/2025
 */
@Entity
@Setter
@Getter
public class FeeItem extends BaseEntity {


    @Column(unique = true, nullable = false)
    private String feeCode; // e.g., "TUITION", "LAB_FEE"

    private String name;
    private String description;
    private boolean isRefundable;

    public static FeeItem fromCommand(CreateFeeItem createFeeItem) {
        if (createFeeItem == null) {
            return null;
        }
        FeeItem feeItem = new FeeItem();
        feeItem.update(createFeeItem);
        return feeItem;
    }

    public void update(CreateFeeItem createFeeItem) {
        this.setFeeCode(createFeeItem.getFeeCode());
        this.setName(createFeeItem.getName());
        this.setDescription(createFeeItem.getDescription());
        this.setRefundable(createFeeItem.isRefundable());
    }
}
