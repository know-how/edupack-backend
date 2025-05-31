package com.edupack.feesmanagement.Models;

import com.edupack.commons.jpa.Models.BaseEntity;
import com.edupack.feesmanagement.services.commands.CreateFeeType;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import lombok.Getter;
import lombok.Setter;

/**
 * @Author : Knowleldge Kwaramba
 * @Project : edupack-backend
 * @Package : com.edupack.feesmanagement.Models
 * @DATE : 10/26/2024
 */
@Entity
@Getter
@Setter
public class FeeType extends BaseEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String name;

    private String description;

    public static FeeType fromCommand(CreateFeeType createFeeType){
        if(createFeeType==null){
            return null;
        }
        FeeType feeType = new FeeType();
        feeType.update(createFeeType);
        return feeType;
    }

    public void update(CreateFeeType createFeeType){
        this.setName(createFeeType.getName());
        this.setDescription(createFeeType.getDescription());
    }
}
