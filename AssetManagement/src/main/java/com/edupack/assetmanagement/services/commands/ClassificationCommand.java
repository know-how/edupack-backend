package com.edupack.assetmanagement.services.commands;

public record ClassificationCommand(
        String code,
        String classification,
        String notes) {
}
