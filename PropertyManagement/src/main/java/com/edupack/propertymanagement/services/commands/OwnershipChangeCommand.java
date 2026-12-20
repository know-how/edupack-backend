package com.edupack.propertymanagement.services.commands;

import java.math.BigDecimal;
import java.time.LocalDate;

public record OwnershipChangeCommand(
        Integer cessionNumber,
        LocalDate cessionDate,
        String natureOfChange,
        String newOwner,
        String previousOwnerName,
        String previousOwnerId,
        String previousOwnerContact,
        LocalDate yearOfPurchase,
        LocalDate yearSold,
        Long toCampusId,
        Long toLocationId,
        Long toCostCenterId,
        String toFundSource,
        LocalDate effectiveDate,
        Boolean dispose,
        BigDecimal saleProceeds,
        String buyer,
        String fundingClearanceReference) {
}
