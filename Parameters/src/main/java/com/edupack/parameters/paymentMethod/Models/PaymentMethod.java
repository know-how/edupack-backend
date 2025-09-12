package com.edupack.parameters.paymentMethod.Models;

import com.edupack.commons.jpa.Models.BaseEntity;
import com.edupack.parameters.currency.context.Models.SystemCurrency;
import com.edupack.parameters.paymentMethod.services.commands.CreatePaymentMethod;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Entity;
import jakarta.persistence.ManyToOne;
import lombok.Getter;
import lombok.Setter;
import lombok.val;

/**
 * @Author : Knowleldge Kwaramba
 * @Project : edupack-backend
 * @Package : com.edupack.parameters.paymentMethod.Models
 * @DATE : 06/28/2025
 */
@Entity
@Setter
@Getter
public class PaymentMethod extends BaseEntity {

    private String name;

    private String description;

    @ManyToOne(cascade = CascadeType.ALL)
    private SystemCurrency systemCurrency;

    public static PaymentMethod fromCommand(CreatePaymentMethod createPaymentMethod) {
        if (createPaymentMethod == null) {
            return null;
        }
        val paymentMethod = new PaymentMethod();
        paymentMethod.update(createPaymentMethod);
        return paymentMethod;
    }

    public void update(CreatePaymentMethod createPaymentMethod) {
        this.setName(createPaymentMethod.getName());
        this.setDescription(createPaymentMethod.getDescription());
    }
}
