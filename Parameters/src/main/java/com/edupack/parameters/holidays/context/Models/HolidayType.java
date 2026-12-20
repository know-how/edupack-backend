package com.edupack.parameters.holidays.context.Models;

import com.edupack.commons.jpa.Models.BaseEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Entity
@Table(name = "holiday_types")
public class HolidayType extends BaseEntity {

    @Column(nullable = false, length = 120)
    private String name;

    @Column(length = 500)
    private String description;

    public static String canonicalName(String value) {
        if (value == null || value.isBlank()) {
            return "Public Holiday";
        }
        String raw = value.trim();
        String normalized = raw.toUpperCase().replaceAll("[^A-Z0-9]+", "_");
        return switch (normalized) {
            case "PUBLIC", "PUBLIC_HOLIDAY" -> "Public Holiday";
            case "GOVERNMENT", "GOVERNMENT_HOLIDAY" -> "Government Holiday";
            case "SCHOOL", "SCHOOL_HOLIDAY" -> "School Holiday";
            case "NATIONAL", "NATIONAL_HOLIDAY" -> "National Holiday";
            case "FEDERAL", "FEDERAL_HOLIDAY" -> "Federal Holiday";
            case "RELIGIOUS", "RELIGIOUS_HOLIDAY" -> "Religious Holiday";
            case "BANK_HOLIDAY", "BANK" -> "Bank Holiday";
            case "OBSERVANCE" -> "Observance";
            case "INSTITUTIONAL", "INSTITUTIONAL_HOLIDAY" -> "Institutional Holiday";
            default -> raw;
        };
    }
}
