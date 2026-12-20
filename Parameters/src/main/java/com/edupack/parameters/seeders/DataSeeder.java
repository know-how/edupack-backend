package com.edupack.parameters.seeders;

import com.edupack.parameters.country.context.Country;
import com.edupack.parameters.country.context.CountryCatalog;
import com.edupack.parameters.country.context.CountryDao;
import com.edupack.parameters.holidays.context.Models.HolidayDefinition;
import com.edupack.parameters.holidays.context.Models.HolidayType;
import com.edupack.parameters.holidays.context.Repositories.HolidayDefinitionRepository;
import com.edupack.parameters.holidays.context.Repositories.HolidayTypeRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@RequiredArgsConstructor
public class DataSeeder implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(DataSeeder.class);
    private static final String ZIMBABWE_COUNTRY_CODE = "ZW";

    private final HolidayDefinitionRepository holidayDefinitionRepository;
    private final CountryDao countryDao;
    private final HolidayTypeRepository holidayTypeRepository;

    @Override
    @Transactional
    public void run(String... args) {
        if (holidayDefinitionRepository.count() > 0) {
            log.info("Holiday definitions already exist in the database. Skipping seeding process.");
            return;
        }
        log.info("No holiday definitions found in the database. Seeding initial data for Zimbabwe...");
        seedZimbabweHolidays();
    }

    private void seedZimbabweHolidays() {
        record HolidaySeedData(String name, int day, int month) {}
        List<HolidaySeedData> holidays = List.of(
                new HolidaySeedData("New Year's Day", 1, 1),
                new HolidaySeedData("Independence Day", 18, 4),
                new HolidaySeedData("Workers' Day", 1, 5),
                new HolidaySeedData("Africa Day", 25, 5),
                new HolidaySeedData("Unity Day", 22, 12),
                new HolidaySeedData("Christmas Day", 25, 12),
                new HolidaySeedData("Boxing Day", 26, 12)
        );
        Country country = countryDao.findAll().stream()
                .filter(c -> !c.isDeleted() && ZIMBABWE_COUNTRY_CODE.equalsIgnoreCase(c.getCode()))
                .findFirst()
                .orElseGet(() -> {
                    Country created = new Country();
                    created.setCode(ZIMBABWE_COUNTRY_CODE);
                    CountryCatalog.CountryEntry entry = CountryCatalog.find(ZIMBABWE_COUNTRY_CODE);
                    created.setName(entry == null ? "Zimbabwe" : entry.name());
                    if (entry != null) {
                        created.setDialCode(entry.dialCode());
                        created.setCurrencyCode(entry.currencyCode());
                        created.setCurrencyName(entry.currencyName());
                        created.setRegion(entry.region());
                    }
                    created.setDefaultCountry(true);
                    created.setDeleted(false);
                    created.setActive(true);
                    return countryDao.save(created);
                });
        HolidayType publicHoliday = holidayTypeRepository.findByNameIgnoreCaseAndDeletedFalse("Public Holiday")
                .orElseGet(() -> {
                    HolidayType type = new HolidayType();
                    type.setName("Public Holiday");
                    type.setDescription("National public holidays observed across government, schools and institutions.");
                    type.setDeleted(false);
                    type.setActive(true);
                    return holidayTypeRepository.save(type);
                });
        List<HolidayDefinition> holidaysToCreate = holidays.stream().map(data -> {
            HolidayDefinition definition = new HolidayDefinition();
            definition.setName(data.name());
            definition.setCountry(country);
            definition.setHolidayType(publicHoliday);
            definition.setRecurring(true);
            definition.setRecurrenceDayOfMonth(data.day());
            definition.setRecurrenceMonth(data.month());
            definition.setDeleted(false);
            definition.setActive(true);
            return definition;
        }).toList();
        holidayDefinitionRepository.saveAll(holidaysToCreate);
        log.info("Successfully seeded {} holiday definitions for Zimbabwe.", holidaysToCreate.size());
    }
}
