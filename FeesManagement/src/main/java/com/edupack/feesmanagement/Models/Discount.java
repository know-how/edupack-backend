package com.edupack.feesmanagement.Models;

import com.edupack.commons.jpa.Models.BaseEntity;
import com.edupack.feesmanagement.Models.Enums.DiscountType;
import com.edupack.feesmanagement.services.commands.CreateDiscountCommand;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

/**
 * @Author : Knowleldge Kwaramba
 * @Project : edupack-backend
 * @Package : com.edupack.feesmanagement.Models
 * @DATE : 04/26/2025
 */
@Entity
@Getter
@Setter
public class Discount extends BaseEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;

    @Column(unique = true, nullable = false)
    private String code;

    private String description;

    @Enumerated(EnumType.STRING)
    private DiscountType discountType;

    public static Discount fromCommand(CreateDiscountCommand createDiscount){
        if (createDiscount == null) return null;
        Discount discount = new Discount();
        discount.update(createDiscount);
        return discount;
    }

    public void update(CreateDiscountCommand createDiscount){
        this.setCode(createDiscount.getCode());
        this.setDescription(createDiscount.getDescription());
        this.setDiscountType(createDiscount.getDiscountType());
    }
}
