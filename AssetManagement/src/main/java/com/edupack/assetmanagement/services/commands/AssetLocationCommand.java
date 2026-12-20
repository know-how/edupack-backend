package com.edupack.assetmanagement.services.commands;

public record AssetLocationCommand(
        String code,
        String locationName,
        String area,
        String notes,
        Long campusId) {
}
