package com.edupack.parameters.country.context;

import java.text.Collator;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * Complete ISO-3166 alpha-2 country catalogue with common dial codes and currencies.
 */
public final class CountryCatalog {

    private static final Map<String, String[]> EXTRA = new LinkedHashMap<>();
    static {
        EXTRA.put("ZW", new String[]{"+263", "USD", "United States Dollar", "Africa"});
        EXTRA.put("ZA", new String[]{"+27", "ZAR", "South African Rand", "Africa"});
        EXTRA.put("ZM", new String[]{"+260", "ZMW", "Zambian Kwacha", "Africa"});
        EXTRA.put("BW", new String[]{"+267", "BWP", "Botswana Pula", "Africa"});
        EXTRA.put("MZ", new String[]{"+258", "MZN", "Mozambican Metical", "Africa"});
        EXTRA.put("MW", new String[]{"+265", "MWK", "Malawian Kwacha", "Africa"});
        EXTRA.put("TZ", new String[]{"+255", "TZS", "Tanzanian Shilling", "Africa"});
        EXTRA.put("KE", new String[]{"+254", "KES", "Kenyan Shilling", "Africa"});
        EXTRA.put("UG", new String[]{"+256", "UGX", "Ugandan Shilling", "Africa"});
        EXTRA.put("NA", new String[]{"+264", "NAD", "Namibian Dollar", "Africa"});
        EXTRA.put("GH", new String[]{"+233", "GHS", "Ghanaian Cedi", "Africa"});
        EXTRA.put("NG", new String[]{"+234", "NGN", "Nigerian Naira", "Africa"});
        EXTRA.put("EG", new String[]{"+20", "EGP", "Egyptian Pound", "Africa"});
        EXTRA.put("US", new String[]{"+1", "USD", "United States Dollar", "Americas"});
        EXTRA.put("GB", new String[]{"+44", "GBP", "Pound Sterling", "Europe"});
        EXTRA.put("CA", new String[]{"+1", "CAD", "Canadian Dollar", "Americas"});
        EXTRA.put("AU", new String[]{"+61", "AUD", "Australian Dollar", "Oceania"});
        EXTRA.put("NZ", new String[]{"+64", "NZD", "New Zealand Dollar", "Oceania"});
        EXTRA.put("IN", new String[]{"+91", "INR", "Indian Rupee", "Asia"});
        EXTRA.put("CN", new String[]{"+86", "CNY", "Chinese Yuan", "Asia"});
        EXTRA.put("AE", new String[]{"+971", "AED", "UAE Dirham", "Asia"});
        EXTRA.put("FR", new String[]{"+33", "EUR", "Euro", "Europe"});
        EXTRA.put("DE", new String[]{"+49", "EUR", "Euro", "Europe"});
        EXTRA.put("BR", new String[]{"+55", "BRL", "Brazilian Real", "Americas"});
    }

    private CountryCatalog() {}

    public record CountryEntry(String code, String name, String dialCode, String currencyCode, String currencyName, String region, String flag) {}

    public static List<CountryEntry> all() {
        Locale display = Locale.ENGLISH;
        List<CountryEntry> list = new ArrayList<>();
        for (String code : Locale.getISOCountries()) {
            Locale locale = Locale.forLanguageTag("und-" + code);
            String name = locale.getDisplayCountry(display);
            if (name == null || name.isBlank()) name = code;
            String[] extra = EXTRA.getOrDefault(code, new String[]{"", "", "", regionFor(locale)});
            String flag = flagFor(code);
            list.add(new CountryEntry(code, name, extra[0], extra[1], extra[2], extra[3], flag));
        }
        list.sort(Comparator.comparing(CountryEntry::name, Collator.getInstance(Locale.ENGLISH)));
        return list;
    }

    public static CountryEntry find(String code) {
        if (code == null) return null;
        return all().stream().filter(c -> c.code().equalsIgnoreCase(code)).findFirst().orElse(null);
    }

    private static String regionFor(Locale locale) {
        String region = locale.getDisplayCountry(Locale.ENGLISH);
        return region == null ? "" : region;
    }

    private static String flagFor(String code) {
        StringBuilder sb = new StringBuilder();
        for (char ch : code.toUpperCase(Locale.ROOT).toCharArray()) {
            sb.appendCodePoint(0x1F1E6 + (ch - 'A'));
        }
        return sb.toString();
    }
}
