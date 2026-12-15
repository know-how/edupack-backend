package com.edupack.propertymanagement.services.commands;

public record CreatePropertyCommand(
        String accountNumber,
        String ownershipType,
        String meterStatus) {
}
