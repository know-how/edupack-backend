package com.edupack.parameters.holidays.context.services;

import com.edupack.parameters.country.context.Country;
import com.edupack.parameters.country.context.CountryCatalog;
import com.edupack.parameters.country.context.CountryDao;
import com.edupack.parameters.holidays.context.Models.Holiday;
import com.edupack.parameters.holidays.context.Models.HolidayDefinition;
import com.edupack.parameters.holidays.context.Models.HolidayGenerationHistory;
import com.edupack.parameters.holidays.context.Models.HolidayType;
import com.edupack.parameters.holidays.context.Repositories.HolidayDefinitionRepository;
import com.edupack.parameters.holidays.context.Repositories.HolidayGenerationHistoryRepository;
import com.edupack.parameters.holidays.context.Repositories.HolidayRepository;
import com.edupack.parameters.holidays.context.Repositories.HolidayTypeRepository;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

@Slf4j
@Service
@RequiredArgsConstructor
public class HolidayGenerationService {

    private final HolidayDefinitionRepository holidayDefinitionRepository;
    private final HolidayRepository holidayRepository;
    private final HolidayGenerationHistoryRepository historyRepository;
    private final CountryDao countryDao;
    private final HolidayTypeRepository holidayTypeRepository;

    @PersistenceContext
    private EntityManager entityManager;

    @Transactional
    public void generateHolidaysForYearAndCountry(int year, String countryCode) {
        generateAndRecord(year, countryCode, "MANUAL", "system");
    }

    @Transactional
    public Map<String, Object> generateAndRecord(int year, String countryCode, String runType, String runBy) {
        String code = countryCode == null ? "ZW" : countryCode.trim().toUpperCase(Locale.ROOT);
        if (code.length() != 2 || !code.chars().allMatch(Character::isLetter)) {
            throw new IllegalArgumentException("countryCode must be a 2-letter ISO code");
        }
        ensureCountry(code);
        int definitionsCount = ensureDefinitions(code);
        List<HolidayDefinition> definitions = holidayDefinitionRepository.findByIsRecurringTrueAndCountry_Code(code);
        Set<LocalDate> existing = holidayRepository.findHolidayDatesByYearAndCountryCode(year, code);
        List<Holiday> toCreate = new ArrayList<>();
        int skipped = 0;
        for (HolidayDefinition definition : definitions) {
            if (!definition.isRecurring() || definition.getRecurrenceMonth() == null || definition.getRecurrenceDayOfMonth() == null) {
                continue;
            }
            try {
                LocalDate date = LocalDate.of(year, definition.getRecurrenceMonth(), definition.getRecurrenceDayOfMonth());
                if (existing.contains(date)) {
                    skipped++;
                    continue;
                }
                Holiday holiday = new Holiday();
                holiday.setDate(date);
                holiday.setDefinition(definition);
                holiday.setCountryCode(code);
                holiday.setSource("GENERATED");
                holiday.setDeleted(false);
                holiday.setActive(true);
                toCreate.add(holiday);
                existing.add(date);
            } catch (Exception ex) {
                log.warn("Invalid recurrence for holiday definition {}: {}", definition.getName(), ex.getMessage());
            }
        }
        if (!toCreate.isEmpty()) {
            holidayRepository.saveAll(toCreate);
        }
        HolidayGenerationHistory history = new HolidayGenerationHistory();
        history.setCountryCode(code);
        history.setHolidayYear(year);
        history.setDefinitionsCount(definitionsCount);
        history.setGeneratedCount(toCreate.size());
        history.setSkippedCount(skipped);
        history.setRunType(runType == null ? "MANUAL" : runType);
        history.setRunBy(runBy == null ? "system" : runBy);
        history.setGeneratedAt(LocalDateTime.now());
        history.setNotes("Generated " + toCreate.size() + " holiday(s), skipped " + skipped + " existing holiday(s)");
        history = historyRepository.save(history);
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("historyId", history.getId());
        result.put("countryCode", code);
        result.put("year", year);
        result.put("definitions", definitionsCount);
        result.put("generated", toCreate.size());
        result.put("skipped", skipped);
        result.put("runType", history.getRunType());
        result.put("generatedAt", history.getGeneratedAt());
        log.info("Holiday generation [{}] country={} year={} definitions={} generated={} skipped={}",
                history.getRunType(), code, year, definitionsCount, toCreate.size(), skipped);
        return result;
    }

    @Transactional
    public List<Map<String, Object>> generateForAllCountries(int year, String runType, String runBy) {
        Set<String> codes = new LinkedHashSet<>();
        try {
            List<Country> countries = countryDao.findAll();
            for (Country country : countries) {
                if (!country.isDeleted() && country.getCode() != null && country.getCode().length() == 2) {
                    codes.add(country.getCode().toUpperCase(Locale.ROOT));
                }
            }
        } catch (Exception ex) {
            log.warn("Could not read countries for holiday generation: {}", ex.getMessage());
        }
        if (codes.isEmpty()) {
            codes.add("ZW");
        }
        List<Map<String, Object>> results = new ArrayList<>();
        for (String code : codes) {
            results.add(generateAndRecord(year, code, runType, runBy));
        }
        return results;
    }

    @Transactional
    public int ensureDefinitions(String countryCode) {
        String code = countryCode.toUpperCase(Locale.ROOT);
        Country country = ensureCountry(code);
        List<HolidayDefinition> existing = holidayDefinitionRepository
                .findByCountry_CodeAndDeletedFalseOrderByRecurrenceMonthAscRecurrenceDayOfMonthAsc(code);
        Set<String> names = new LinkedHashSet<>();
        for (HolidayDefinition def : existing) {
            names.add(def.getName().toLowerCase(Locale.ROOT));
        }
        for (HolidayTemplateCatalog.Template template : HolidayTemplateCatalog.forCountry(code)) {
            if (names.contains(template.name().toLowerCase(Locale.ROOT))) {
                continue;
            }
            HolidayDefinition definition = new HolidayDefinition();
            definition.setName(template.name());
            definition.setCountry(country);
            definition.setRecurring(true);
            definition.setRecurrenceMonth(template.month());
            definition.setRecurrenceDayOfMonth(template.day());
            definition.setHolidayType(resolveHolidayType(template.type()));
            definition.setPaid(template.paid());
            definition.setAppliesTo("ALL");
            definition.setDeleted(false);
            definition.setActive(true);
            holidayDefinitionRepository.save(definition);
        }
        return holidayDefinitionRepository
                .findByCountry_CodeAndDeletedFalseOrderByRecurrenceMonthAscRecurrenceDayOfMonthAsc(code).size();
    }

    private Country ensureCountry(String code) {
        return countryDao.findAll().stream()
                .filter(c -> !c.isDeleted() && code.equalsIgnoreCase(c.getCode()))
                .findFirst()
                .orElseGet(() -> {
                    CountryCatalog.CountryEntry entry = CountryCatalog.find(code);
                    Country country = new Country();
                    country.setCode(code);
                    country.setName(entry != null ? entry.name() : code);
                    if (entry != null) {
                        country.setDialCode(entry.dialCode());
                        country.setCurrencyCode(entry.currencyCode());
                        country.setCurrencyName(entry.currencyName());
                        country.setRegion(entry.region());
                    }
                    country.setDeleted(false);
                    country.setActive(true);
                    return countryDao.save(country);
                });
    }

    private HolidayType resolveHolidayType(String rawType) {
        String name = HolidayType.canonicalName(rawType);
        return holidayTypeRepository.findByNameIgnoreCaseAndDeletedFalse(name)
                .orElseGet(() -> {
                    HolidayType type = new HolidayType();
                    type.setName(name);
                    type.setDescription("Auto-created holiday type");
                    type.setDeleted(false);
                    type.setActive(true);
                    return holidayTypeRepository.save(type);
                });
    }
}
