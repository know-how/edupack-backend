package com.edupack.parameters.holidays.context.services;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Public holiday templates used to automatically create recurring definitions per country.
 */
public final class HolidayTemplateCatalog {

    public record Template(String name, int month, int day, String type, boolean paid) {}

    private static final Map<String, List<Template>> TEMPLATES = new LinkedHashMap<>();

    static {
        TEMPLATES.put("ZW", List.of(
                new Template("New Year's Day", 1, 1, "PUBLIC", true),
                new Template("Robert Gabriel Mugabe National Youth Day", 2, 21, "PUBLIC", true),
                new Template("International Women's Day", 3, 8, "OBSERVANCE", true),
                new Template("Independence Day", 4, 18, "PUBLIC", true),
                new Template("Workers' Day", 5, 1, "PUBLIC", true),
                new Template("Africa Day", 5, 25, "PUBLIC", true),
                new Template("Heroes' Day", 8, 10, "PUBLIC", true),
                new Template("Defence Forces Day", 8, 11, "PUBLIC", true),
                new Template("Unity Day", 12, 22, "PUBLIC", true),
                new Template("Christmas Day", 12, 25, "PUBLIC", true),
                new Template("Boxing Day", 12, 26, "PUBLIC", true)
        ));
        TEMPLATES.put("ZA", List.of(
                new Template("New Year's Day", 1, 1, "PUBLIC", true),
                new Template("Human Rights Day", 3, 21, "PUBLIC", true),
                new Template("Freedom Day", 4, 27, "PUBLIC", true),
                new Template("Workers' Day", 5, 1, "PUBLIC", true),
                new Template("Youth Day", 6, 16, "PUBLIC", true),
                new Template("National Women's Day", 8, 9, "PUBLIC", true),
                new Template("Heritage Day", 9, 24, "PUBLIC", true),
                new Template("Day of Reconciliation", 12, 16, "PUBLIC", true),
                new Template("Christmas Day", 12, 25, "PUBLIC", true),
                new Template("Day of Goodwill", 12, 26, "PUBLIC", true)
        ));
        TEMPLATES.put("GB", List.of(
                new Template("New Year's Day", 1, 1, "BANK_HOLIDAY", true),
                new Template("Christmas Day", 12, 25, "BANK_HOLIDAY", true),
                new Template("Boxing Day", 12, 26, "BANK_HOLIDAY", true)
        ));
        TEMPLATES.put("US", List.of(
                new Template("New Year's Day", 1, 1, "FEDERAL", true),
                new Template("Juneteenth National Independence Day", 6, 19, "FEDERAL", true),
                new Template("Independence Day", 7, 4, "FEDERAL", true),
                new Template("Veterans Day", 11, 11, "FEDERAL", true),
                new Template("Christmas Day", 12, 25, "FEDERAL", true)
        ));
        TEMPLATES.put("KE", List.of(
                new Template("New Year's Day", 1, 1, "PUBLIC", true),
                new Template("International Women's Day", 3, 8, "PUBLIC", true),
                new Template("Labour Day", 5, 1, "PUBLIC", true),
                new Template("Madaraka Day", 6, 1, "PUBLIC", true),
                new Template("Mashujaa Day", 10, 20, "PUBLIC", true),
                new Template("Jamhuri Day", 12, 12, "PUBLIC", true),
                new Template("Christmas Day", 12, 25, "PUBLIC", true),
                new Template("Boxing Day", 12, 26, "PUBLIC", true)
        ));
        TEMPLATES.put("NG", List.of(
                new Template("New Year's Day", 1, 1, "PUBLIC", true),
                new Template("Workers' Day", 5, 1, "PUBLIC", true),
                new Template("Children's Day", 5, 27, "PUBLIC", true),
                new Template("Democracy Day", 6, 12, "PUBLIC", true),
                new Template("Independence Day", 10, 1, "PUBLIC", true),
                new Template("Christmas Day", 12, 25, "PUBLIC", true),
                new Template("Boxing Day", 12, 26, "PUBLIC", true)
        ));
        TEMPLATES.put("ZM", List.of(
                new Template("New Year's Day", 1, 1, "PUBLIC", true),
                new Template("International Women's Day", 3, 8, "PUBLIC", true),
                new Template("Labour Day", 5, 1, "PUBLIC", true),
                new Template("Africa Freedom Day", 5, 25, "PUBLIC", true),
                new Template("Heroes' Day", 7, 5, "PUBLIC", true),
                new Template("Unity Day", 7, 6, "PUBLIC", true),
                new Template("Farmers' Day", 8, 3, "PUBLIC", true),
                new Template("Independence Day", 10, 24, "PUBLIC", true),
                new Template("Christmas Day", 12, 25, "PUBLIC", true)
        ));
        TEMPLATES.put("BW", List.of(
                new Template("New Year's Day", 1, 1, "PUBLIC", true),
                new Template("New Year's Holiday", 1, 2, "PUBLIC", true),
                new Template("Labour Day", 5, 1, "PUBLIC", true),
                new Template("Sir Seretse Khama Day", 7, 1, "PUBLIC", true),
                new Template("President's Day", 7, 15, "PUBLIC", true),
                new Template("Botswana Day", 9, 30, "PUBLIC", true),
                new Template("Christmas Day", 12, 25, "PUBLIC", true),
                new Template("Boxing Day", 12, 26, "PUBLIC", true)
        ));
        TEMPLATES.put("MZ", List.of(
                new Template("New Year's Day", 1, 1, "PUBLIC", true),
                new Template("Heroes' Day", 2, 3, "PUBLIC", true),
                new Template("Women's Day", 4, 7, "PUBLIC", true),
                new Template("Workers' Day", 5, 1, "PUBLIC", true),
                new Template("Independence Day", 6, 25, "PUBLIC", true),
                new Template("Victory Day", 9, 7, "PUBLIC", true),
                new Template("Peace and Reconciliation Day", 10, 4, "PUBLIC", true),
                new Template("Family Day", 12, 25, "PUBLIC", true)
        ));
        TEMPLATES.put("AU", List.of(
                new Template("New Year's Day", 1, 1, "PUBLIC", true),
                new Template("Australia Day", 1, 26, "PUBLIC", true),
                new Template("Anzac Day", 4, 25, "PUBLIC", true),
                new Template("Christmas Day", 12, 25, "PUBLIC", true),
                new Template("Boxing Day", 12, 26, "PUBLIC", true)
        ));
        TEMPLATES.put("CA", List.of(
                new Template("New Year's Day", 1, 1, "PUBLIC", true),
                new Template("Canada Day", 7, 1, "PUBLIC", true),
                new Template("Remembrance Day", 11, 11, "PUBLIC", true),
                new Template("Christmas Day", 12, 25, "PUBLIC", true),
                new Template("Boxing Day", 12, 26, "PUBLIC", true)
        ));
        TEMPLATES.put("IN", List.of(
                new Template("Republic Day", 1, 26, "PUBLIC", true),
                new Template("Independence Day", 8, 15, "PUBLIC", true),
                new Template("Gandhi Jayanti", 10, 2, "PUBLIC", true),
                new Template("Christmas Day", 12, 25, "PUBLIC", true)
        ));
        TEMPLATES.put("AE", List.of(
                new Template("New Year's Day", 1, 1, "PUBLIC", true),
                new Template("Commemoration Day", 11, 30, "PUBLIC", true),
                new Template("National Day", 12, 2, "PUBLIC", true),
                new Template("National Day Holiday", 12, 3, "PUBLIC", true)
        ));
        TEMPLATES.put("FR", List.of(
                new Template("New Year's Day", 1, 1, "PUBLIC", true),
                new Template("Labour Day", 5, 1, "PUBLIC", true),
                new Template("Victory in Europe Day", 5, 8, "PUBLIC", true),
                new Template("Bastille Day", 7, 14, "PUBLIC", true),
                new Template("Armistice Day", 11, 11, "PUBLIC", true),
                new Template("Christmas Day", 12, 25, "PUBLIC", true)
        ));
        TEMPLATES.put("DE", List.of(
                new Template("New Year's Day", 1, 1, "PUBLIC", true),
                new Template("Labour Day", 5, 1, "PUBLIC", true),
                new Template("German Unity Day", 10, 3, "PUBLIC", true),
                new Template("Christmas Day", 12, 25, "PUBLIC", true),
                new Template("Second Day of Christmas", 12, 26, "PUBLIC", true)
        ));
    }

    private HolidayTemplateCatalog() {}

    public static List<Template> forCountry(String countryCode) {
        String code = countryCode == null ? "" : countryCode.toUpperCase();
        List<Template> specific = TEMPLATES.get(code);
        if (specific != null) {
            return specific;
        }
        return List.of(
                new Template("New Year's Day", 1, 1, "PUBLIC", true),
                new Template("Labour Day", 5, 1, "PUBLIC", true),
                new Template("Christmas Day", 12, 25, "PUBLIC", true),
                new Template("Boxing Day", 12, 26, "PUBLIC", true)
        );
    }

    public static List<String> supportedCountries() {
        return List.copyOf(TEMPLATES.keySet());
    }
}
