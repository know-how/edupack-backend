package com.edupack.assetmanagement.services.commands;

public record CategoryCommand(
        String code,
        String category,
        String notes) {
}
