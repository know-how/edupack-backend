package com.edupack.receipting.Models;

import com.edupack.commons.jpa.Models.BaseEntity;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import com.edupack.parameters.currency.context.Models.Money;
import com.edupack.financial.Model.FinancialLedgerAccount;

/**
 * @Author : Knowleldge Kwaramba
 * @Project : edupack-backend
 * @Package : com.edupack.receipting.Models
 * @DATE : 06/29/2025
 */
@Entity
@Setter
@Getter
public class ReceiptingSupplierInvoiceLineItem extends BaseEntity {
        @ManyToOne(fetch = FetchType.LAZY)
        @JoinColumn(name = "supplier_invoice_id", nullable = false)
        private ReceiptingSupplierInvoice supplierInvoice;

        @Column(nullable = false)
        private String itemDescription;

        @Column(nullable = false)
        private BigDecimal quantity;

        @Embedded
        @AttributeOverrides({
                        @AttributeOverride(name = "amount", column = @Column(name = "unit_price", precision = 19, scale = 4)),
                        @AttributeOverride(name = "currency", column = @Column(name = "unit_currency"))
        })
        private Money unitPrice;

        @Embedded
        @AttributeOverrides({
                        @AttributeOverride(name = "amount", column = @Column(name = "line_total", precision = 19, scale = 4)),
                        @AttributeOverride(name = "currency", column = @Column(name = "line_currency"))
        })
        private Money lineTotal;

        @ManyToOne(fetch = FetchType.LAZY)
        @JoinColumn(name = "gl_account_id", nullable = false)
        private FinancialLedgerAccount expenseAccount; // GL account to debit for this line item

        @Column(precision = 5, scale = 2)
        private BigDecimal taxRate; // e.g., VAT rate for this item
}
