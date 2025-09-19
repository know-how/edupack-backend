package com.edupack.parameters.seeders;

/**
 * @Author : Knowleldge Kwaramba
 * @Project : edupack-backend
 * @Package : com.edupack.parameters.seeders
 * @DATE : 09/18/2025-11:42
 */

import com.edupack.parameters.holidays.context.Models.HolidayDefinition;
import com.edupack.parameters.holidays.context.Repositories.HolidayDefinitionRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.stream.Collectors;

/**
 * A component that runs on application startup to seed the database with essential data.
 * This seeder is responsible for populating the initial set of public holiday definitions
 * for Zimbabwe if they do not already exist.
 */
@Component
@RequiredArgsConstructor // Lombok annotation for clean constructor injection
public class DataSeeder implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(DataSeeder.class);
    private static final String ZIMBABWE_COUNTRY_CODE = "ZW";

    private final HolidayDefinitionRepository holidayDefinitionRepository;

    /**
     * The main execution method that is called by Spring Boot on startup.
     *
     * @param args incoming command line arguments
     * @throws Exception on error
     */
    @Override
    @Transactional // It's good practice to wrap seeding logic in a transaction
    public void run(String... args) throws Exception {
        // Check if holiday definitions already exist to ensure idempotency.
        if (holidayDefinitionRepository.count() == 0) {
            log.info("No holiday definitions found in the database. Seeding initial data for Zimbabwe...");
            seedZimbabweHolidays();
        } else {
            log.info("Holiday definitions already exist in the database. Skipping seeding process.");
        }
    }

    /**
     * Creates and saves the default set of recurring public holidays for Zimbabwe.
     */
    private void seedZimbabweHolidays() {
        // A clean, immutable way to define the seed data.
        record HolidaySeedData(String name, int day, int month) {}

        List<HolidaySeedData> holidays = List.of(
                new HolidaySeedData("New Year's Day", 1, 1),
                new HolidaySeedData("Independence Day", 18, 4),
                new HolidaySeedData("Workers' Day", 1, 5),
                new HolidaySeedData("Africa Day", 25, 5),
                new HolidaySeedData("Unity Day", 22, 12),
                new HolidaySeedData("Christmas Day", 25, 12),
                new HolidaySeedData("Boxing Day", 26, 12)
                // Note: Floating holidays like Easter, Heroes' Day are not included
                // as they require a more complex date calculation logic.
        );

        // Map the seed data to HolidayDefinition entities
        List<HolidayDefinition> holidaysToCreate = holidays.stream()
                .map(data -> {
                    HolidayDefinition definition = new HolidayDefinition();
                    definition.setName(data.name());
                    definition.setCountryCode(ZIMBABWE_COUNTRY_CODE);
                    definition.setRecurring(true);
                    definition.setRecurrenceDayOfMonth(data.day());
                    definition.setRecurrenceMonth(data.month());
                    return definition;
                })
                .collect(Collectors.toList());

        // Save all new entities in a single, efficient batch operation.
        holidayDefinitionRepository.saveAll(holidaysToCreate);

        log.info("Successfully seeded {} holiday definitions for Zimbabwe.", holidaysToCreate.size());
    }
}
