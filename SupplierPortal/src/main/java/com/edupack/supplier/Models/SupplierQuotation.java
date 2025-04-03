package com.edupack.supplier.Models;

import com.edupack.commons.jpa.Models.BaseEntity;
import com.edupack.supplier.Services.commands.CreateSupplierQuotation;
import lombok.Getter;
import lombok.Setter;

import jakarta.persistence.*;

/**
 * @author knowhow
 * @Project IntelliJ IDEA
 * @Package com.edupack.supplier.Models
 * @Date 16/8/2023
 */
@Entity
@Getter
@Setter
public class SupplierQuotation extends BaseEntity {
    /* Created by knowhow on 16/8/2023 */

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private Long header;

    private Double amountQuoted;
    private String quoteValidity;

    @OneToOne
    private Supplier supplier;

    @Enumerated(EnumType.STRING)
    private SupplierPaymentTerms paymentTerms;

    private String deliveryPeriod;
    private Boolean meetsRequirements;
    private Boolean hasTax;
    private Boolean hasPraz;
    private Boolean hasVat;
    private Boolean hasLegalDocuments;
    private Double score;

    public static SupplierQuotation fromCommand(CreateSupplierQuotation createSupplierQuotation){
        if (createSupplierQuotation == null){
            return null;
        }
        SupplierQuotation supplierQuotation = new SupplierQuotation();
        supplierQuotation.update(createSupplierQuotation);
        return supplierQuotation;
    }

    public void update(CreateSupplierQuotation updateSupplierQuotation){
        this.setHeader(updateSupplierQuotation.getHeader());
        this.setAmountQuoted(updateSupplierQuotation.getAmountQuoted());
        this.setDeliveryPeriod(updateSupplierQuotation.getDeliveryPeriod());
        this.setHasTax(updateSupplierQuotation.getHasTax());
        this.setHasPraz(updateSupplierQuotation.getHasPraz());
        this.setHasVat(updateSupplierQuotation.getHasVat());
        this.setMeetsRequirements(updateSupplierQuotation.getMeetsRequirements());
        this.setPaymentTerms(updateSupplierQuotation.getPaymentTerms());
        this.setQuoteValidity(updateSupplierQuotation.getQuoteValidity());
//        this.setHasLegalDocuments();
    }

    public boolean meetsRequirements() {
        return meetsRequirements;
    }

    public boolean hasLegalDocuments() {
        return hasLegalDocuments;
    }

    public void setScore(double score) {
        this.score = score;
    }
}
 