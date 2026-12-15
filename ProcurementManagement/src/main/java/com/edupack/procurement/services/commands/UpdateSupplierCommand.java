package com.edupack.procurement.services.commands;

public record UpdateSupplierCommand(
        String name,
        String phoneNumber,
        String email,
        String address,
        String status) {
}
