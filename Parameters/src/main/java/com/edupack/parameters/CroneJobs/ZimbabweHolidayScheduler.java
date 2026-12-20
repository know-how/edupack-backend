package com.edupack.parameters.CroneJobs;

import com.edupack.parameters.holidays.context.services.HolidayGenerationService;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDate;

/**
 * Runs at year end to generate next year's recurring public holiday instances for every
 * configured country while preserving all previous years' holiday history.
 */
@Component
@RequiredArgsConstructor
public class ZimbabweHolidayScheduler {

    private static final Logger log = LoggerFactory.getLogger(ZimbabweHolidayScheduler.class);
    private final HolidayGenerationService holidayGenerationService;

    @Scheduled(cron = "0 0 1 31 12 ?")
    public void scheduleZimbabweHolidayGeneration() {
        int nextYear = LocalDate.now().getYear() + 1;
        log.info("SCHEDULER: Generating public holidays for all countries for year {}.", nextYear);
        try {
            holidayGenerationService.generateForAllCountries(nextYear, "SCHEDULED", "system");
        } catch (Exception e) {
            log.error("SCHEDULER: Holiday generation failed for year {}.", nextYear, e);
        }
    }
}
