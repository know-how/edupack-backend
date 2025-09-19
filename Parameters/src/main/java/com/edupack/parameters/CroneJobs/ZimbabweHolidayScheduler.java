package com.edupack.parameters.CroneJobs;

/**
 * @Author : Knowleldge Kwaramba
 * @Project : edupack-backend
 * @Package : com.edupack.parameters.CroneJobs
 * @DATE : 09/18/2025-11:35
 */

import com.edupack.parameters.holidays.context.services.HolidayGenerationService;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDate;

/**
 * A dedicated scheduler to handle country-specific tasks.
 * This task generates public holidays for Zimbabwe for the upcoming year.
 */
@Component
@RequiredArgsConstructor
public class ZimbabweHolidayScheduler {

    private static final Logger log = LoggerFactory.getLogger(ZimbabweHolidayScheduler.class);
    private static final String ZIMBABWE_COUNTRY_CODE = "ZW";

    private final HolidayGenerationService holidayGenerationService;

    /**
     * Runs on the last day of every year to generate the holidays for the next year.
     * The cron expression "0 0 1 31 12 ?" means:
     * - 0 seconds
     * - 0 minutes
     * - 1 hour (1 AM)
     * - 31st day of the month
     * - 12th month (December)
     * - ? (any day of the week)
     */
//    @Scheduled(cron = "0 0 1 31 12 ?")
    @Scheduled(cron = "0/1 * * * * ?")
    public void scheduleZimbabweHolidayGeneration() {
        int nextYear = LocalDate.now().getYear() + 1;
        log.info("SCHEDULER: Starting job to generate Zimbabwe holidays for the upcoming year: {}.", nextYear);

        try {
            holidayGenerationService.generateHolidaysForYearAndCountry(nextYear, ZIMBABWE_COUNTRY_CODE);
            log.info("SCHEDULER: Successfully completed Zimbabwe holiday generation for year {}.", nextYear);
        } catch (Exception e) {
            // It's crucial to catch exceptions in scheduled tasks to prevent the scheduler from halting.
            log.error("SCHEDULER: An unexpected error occurred during Zimbabwe holiday generation for year {}.", nextYear, e);
        }
    }
}
