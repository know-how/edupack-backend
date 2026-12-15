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

    private String type = "OFFLINE";

    private String ledgerCode;

    private boolean requiresReference;

    private boolean requiresUpload;

    private String transactionFeeType = "NONE";

    private java.math.BigDecimal transactionFeeValue = java.math.BigDecimal.ZERO;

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
        this.setType(createPaymentMethod.getType() == null ? "OFFLINE" : createPaymentMethod.getType());
        this.setLedgerCode(createPaymentMethod.getLedgerCode());
        this.setRequiresReference(createPaymentMethod.isRequiresReference());
        this.setRequiresUpload(createPaymentMethod.isRequiresUpload());
        this.setTransactionFeeType(createPaymentMethod.getTransactionFeeType() == null
                ? "NONE" : createPaymentMethod.getTransactionFeeType());
        this.setTransactionFeeValue(createPaymentMethod.getTransactionFeeValue() == null
                ? java.math.BigDecimal.ZERO : createPaymentMethod.getTransactionFeeValue());
    }
}
