package com.edupack.propertymanagement.services.commands;

import java.math.BigDecimal;

public record UpdatePropertyCommand(
        String houseNumber,
        String standNumber,
        Double standSize,
        Integer establishmentYear,
        BigDecimal propertyValue,
        String ownershipType,
        Double latitude,
        Double longitude,
        Boolean waterConnection,
        Boolean sewerConnection,
        Long meterNumber,
        String meterStatus,
        String propertyType,
        Long campusId,
        Long locationId,
        Long costCenterId,
        Long departmentId,
        String fundSource,
        String transferReason,
        String requestedBy,
        java.time.LocalDate transferEffectiveDate,
        String fundingClearanceReference) {
}
