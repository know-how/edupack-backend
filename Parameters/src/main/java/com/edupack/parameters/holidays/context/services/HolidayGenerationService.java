package com.edupack.parameters.holidays.context.services;

import com.edupack.parameters.holidays.context.Models.Holiday;
import com.edupack.parameters.holidays.context.Models.HolidayDefinition;
import com.edupack.parameters.holidays.context.Repositories.HolidayDefinitionRepository;
import com.edupack.parameters.holidays.context.Repositories.HolidayRepository;
import com.edupack.parameters.holidays.context.services.commands.CreateHoliday;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.val;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;

/**
 * @Author : Knowleldge Kwaramba
 * @Project : edupack-backend
 * @Package : com.edupack.parameters.holidays.context.services
 * @DATE : 09/18/2025-11:30
 */
@Service
@RequiredArgsConstructor
public class HolidayGenerationService {

    private static final Logger log = LoggerFactory.getLogger(HolidayGenerationService.class);

    private final HolidayDefinitionRepository holidayDefinitionRepository;
    private final HolidayRepository holidayRepository;

    /**
     * Generates all missing recurring holidays for a specific year and country.
     * This operation is idempotent and transactional.
     *
     * @param year        The year for which to generate holidays.
     * @param countryCode The 2-letter ISO code of the country.
     */
    @Transactional
    public void generateHolidaysForYearAndCountry(int year, String countryCode) {
        log.info("Starting holiday generation process for country [{}] and year [{}].", countryCode, year);

        // 1. Find all recurring holiday definitions for the specified country.
        List<HolidayDefinition> recurringDefinitions = holidayDefinitionRepository.findByIsRecurringTrueAndCountryCode(countryCode);
        if (recurringDefinitions.isEmpty()) {
            log.warn("No recurring holiday definitions found for country [{}]. Process complete.", countryCode);
            return;
        }

        // 2. Get a set of all dates that are already holidays in the target year.
        Set<LocalDate> existingHolidayDates = holidayRepository.findHolidayDatesByYear(year);
        log.info("Found {} existing holidays for year {}.", existingHolidayDates.size(), year);

        List<Holiday> holidaysToCreate = new ArrayList<>();
        for (HolidayDefinition definition : recurringDefinitions) {
            try {
                LocalDate holidayDate = LocalDate.of(year, definition.getRecurrenceMonth(), definition.getRecurrenceDayOfMonth());

                CreateHoliday createHoliday = new CreateHoliday();
                createHoliday.setDate(holidayDate);

                if (!existingHolidayDates.contains(holidayDate)) {
                    Holiday holiday = Holiday.fromCommand(createHoliday);
                    holiday.setDefinition(definition);
                    holidaysToCreate.add(holiday);
                    log.debug("Queueing new holiday for country [{}]: {} on {}", countryCode, definition.getName(), holidayDate);
                }
            } catch (Exception e) {
                log.error("Could not process recurring holiday definition '{}' (ID: {}). Invalid date config.",
                        definition.getName(), definition.getId(), e);
            }
        }

        if (!holidaysToCreate.isEmpty()) {
            holidayRepository.saveAll(holidaysToCreate);
            log.info("Successfully created {} new holiday instances for country [{}] and year [{}].",
                    holidaysToCreate.size(), countryCode, year);
        } else {
            log.info("No new holidays were needed for country [{}] and year [{}].", countryCode, year);
        }
    }
}
