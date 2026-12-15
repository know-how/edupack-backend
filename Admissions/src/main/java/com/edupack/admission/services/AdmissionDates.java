package com.edupack.admission.services;

import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.OffsetDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;

/**
 * Lenient date parsing for endpoints consumed by the Angular datepickers.
 * Browsers send either ISO strings (with a trailing Z) or formatted dates.
 */
public final class AdmissionDates {

    private static final DateTimeFormatter DD_MM_YYYY = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    private static final DateTimeFormatter DD_MM_YYYY_HH_MM = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    private AdmissionDates() {
    }

    public static LocalDate parseLocalDate(String value) {
        LocalDateTime dateTime = parseLocalDateTime(value);
        return dateTime == null ? null : dateTime.toLocalDate();
    }

    public static LocalDateTime parseLocalDateTime(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        String text = value.trim();
        try {
            return Instant.parse(text).atZone(ZoneId.of("Africa/Harare")).toLocalDateTime();
        } catch (DateTimeParseException ignored) {
            // not an instant
        }
        try {
            return OffsetDateTime.parse(text).atZoneSameInstant(ZoneId.of("Africa/Harare")).toLocalDateTime();
        } catch (DateTimeParseException ignored) {
            // not an offset date-time
        }
        try {
            return LocalDateTime.parse(text);
        } catch (DateTimeParseException ignored) {
            // not an ISO local date-time
        }
        try {
            return LocalDate.parse(text).atStartOfDay();
        } catch (DateTimeParseException ignored) {
            // not an ISO local date
        }
        try {
            return LocalDateTime.parse(text, DD_MM_YYYY_HH_MM);
        } catch (DateTimeParseException ignored) {
            // not dd/MM/yyyy HH:mm
        }
        try {
            return LocalDate.parse(text, DD_MM_YYYY).atStartOfDay();
        } catch (DateTimeParseException ignored) {
            // not dd/MM/yyyy
        }
        return null;
    }

    public static LocalDate parseYear(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        String text = value.trim();
        if (text.matches("\\d{4}")) {
            return LocalDate.of(Integer.parseInt(text), 1, 1);
        }
        return parseLocalDate(text);
    }

    public static String format(LocalDate date) {
        return date == null ? null : DD_MM_YYYY.format(date);
    }

    public static String format(LocalDateTime dateTime) {
        return dateTime == null ? null : DD_MM_YYYY.format(dateTime);
    }
}
