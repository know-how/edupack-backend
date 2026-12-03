package com.edupack.supplier.Services.commands;

import com.edupack.supplier.Models.SupplierPaymentTerms;
import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.Data;

import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;

/**
 * @author knowhow
 * @Project edupack-backend
 * @Package com.edupack.supplier.Services.commands
 * @Date 10/10/2023
 */
@Data
public class CreateSupplierQuotation {
    @JsonIgnore
    private Long id;

    @NotBlank(message = "Supplier should be provided")
    private Long supplier;

    @NotBlank(message = "RFQ header should be provide")
    private Long header;

    @NotNull(message = "Amount quoted should be provided")
    private BigDecimal amountQuoted;

    @NotBlank(message = "Quote validity should be provided")
    private String quoteValidity;

    @NotBlank(message = "Payment terms should be provided")
    private SupplierPaymentTerms paymentTerms;

    @NotBlank(message = "Delivery Period should be provided")
    private String deliveryPeriod;

    private Boolean meetsRequirements;
    private Boolean hasTax;
    private Boolean hasPraz;
    private Boolean hasVat;
}
