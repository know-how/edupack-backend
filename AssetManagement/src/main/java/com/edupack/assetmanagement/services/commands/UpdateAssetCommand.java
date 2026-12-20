package com.edupack.assetmanagement.services.commands;

import java.math.BigDecimal;
import java.time.LocalDate;

public record UpdateAssetCommand(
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
        String notes,
        String status,
        Long campusId,
        Long costCenterId,
        Long departmentId,
        String fundSource,
        String custodian,
        Integer usefulLifeMonths,
        BigDecimal residualValue,
        String depreciationMethod,
        LocalDate inServiceDate) {

    public UpdateAssetCommand(String assetName,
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
        this(assetName, serialNumber, classificationId, groupId, locationId, condition,
                manufacturer, model, value, datePurchased, notes, null,
                null, null, null, null, null, null, null, null, null);
    }
}
