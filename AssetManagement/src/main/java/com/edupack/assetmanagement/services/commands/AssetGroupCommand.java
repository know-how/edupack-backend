package com.edupack.assetmanagement.services.commands;

public record AssetGroupCommand(
        Long typeId,
        String code,
        String groupName,
        String notes) {
}
