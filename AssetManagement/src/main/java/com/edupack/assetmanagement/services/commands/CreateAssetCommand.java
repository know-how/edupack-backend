package com.edupack.assetmanagement.services.commands;

import java.math.BigDecimal;
import java.time.LocalDate;

public record CreateAssetCommand(
        String assetName,
        String serialNumber,
        Long classificationId,
        Long groupId,
        Long locationId,
        String condition,
        String manufacturer,
        String model,
        BigDecimal value,
        LocalDate datePurchased,
        String notes) {
}
