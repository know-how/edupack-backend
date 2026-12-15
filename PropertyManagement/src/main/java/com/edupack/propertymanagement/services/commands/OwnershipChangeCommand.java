package com.edupack.propertymanagement.services.commands;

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
        LocalDate yearSold) {
}
