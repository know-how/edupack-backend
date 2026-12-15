package com.edupack.inventorymanagement.Models.enums;

import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

/**
 * The existing database constraint only permits INCREASE and DECREASE values.
 * NEGATIVE and WRITE_OFF are treated as decreasing adjustments and are stored
 * as DECREASE so that the module remains compatible with the current schema.
 */
@Converter
public class AdjumentTypeConverter implements AttributeConverter<AdjumentType, String> {

    @Override
    public String convertToDatabaseColumn(AdjumentType attribute) {
        if (attribute == null) {
            return null;
        }
        return switch (attribute) {
            case NEGATIVE, WRITE_OFF -> AdjumentType.DECREASE.name();
            default -> attribute.name();
        };
    }

    @Override
    public AdjumentType convertToEntityAttribute(String dbData) {
        if (dbData == null || dbData.isBlank()) {
            return null;
        }
        return AdjumentType.valueOf(dbData);
    }
}
