package com.edupack.assetmanagement.services.commands;

public record AssetTypeCommand(
        Long categoryId,
        String code,
        String typeName,
        String notes) {
}
