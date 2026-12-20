package com.edupack.seed;

import com.edupack.parameters.holidays.context.Models.HolidayType;
import com.edupack.parameters.holidays.context.Repositories.HolidayTypeRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class HolidayTypeSeeder {

    private final HolidayTypeRepository holidayTypeRepository;

    private record HolidayTypeSpec(String name, String description) {}

    private static final HolidayTypeSpec[] TYPES = {
            new HolidayTypeSpec("Public Holiday", "National public holidays observed across government, schools and institutions."),
            new HolidayTypeSpec("Government Holiday", "Holidays declared by government for public offices and state institutions."),
            new HolidayTypeSpec("School Holiday", "Term breaks and school calendar holidays."),
            new HolidayTypeSpec("National Holiday", "Nationally recognised days of significance and celebration."),
            new HolidayTypeSpec("Federal Holiday", "Federal government holidays."),
            new HolidayTypeSpec("Religious Holiday", "Religious observances and festive days."),
            new HolidayTypeSpec("Bank Holiday", "Days on which banks and financial institutions are closed."),
            new HolidayTypeSpec("Observance", "Days of remembrance, awareness or commemoration."),
            new HolidayTypeSpec("Institutional Holiday", "Institute-specific closures and special institutional events.")
    };

    public void seed() {
        int created = 0;
        for (HolidayTypeSpec spec : TYPES) {
            if (holidayTypeRepository.findByNameIgnoreCaseAndDeletedFalse(spec.name()).isPresent()) {
                continue;
            }
            HolidayType type = new HolidayType();
            type.setName(spec.name());
            type.setDescription(spec.description());
            type.setDeleted(false);
            type.setActive(true);
            holidayTypeRepository.save(type);
            created++;
        }
        log.info("[demo-seed] Holiday types: {} created, {} total", created, holidayTypeRepository.count());
    }
}
