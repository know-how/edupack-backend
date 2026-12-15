package com.edupack.procurement.services.commands;

public record CreateOrderAttachmentCommand(
        String name,
        String path) {
}
