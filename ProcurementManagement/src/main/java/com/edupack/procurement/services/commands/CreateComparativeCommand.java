package com.edupack.procurement.services.commands;

import java.math.BigDecimal;

public record CreateComparativeCommand(
        Long supplierId,
        BigDecimal amountQuoted,
        String tax,
        String paymentTerms,
        String quoteValidity,
        String deliveryPeriod,
        String hasVat,
        String hasPraz,
        String hasTax,
        String hasSpecs) {
}
