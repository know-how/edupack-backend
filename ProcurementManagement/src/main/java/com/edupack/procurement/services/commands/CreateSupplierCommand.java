package com.edupack.procurement.services.commands;

public record CreateSupplierCommand(
        String name,
        String phoneNumber,
        String email,
        String address,
        String status) {
}
