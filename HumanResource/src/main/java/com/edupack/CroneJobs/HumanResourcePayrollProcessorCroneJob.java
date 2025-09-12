// In com/edupack/CroneJobs/HumanResourcePayrollProcessorCroneJob.java
package com.edupack.CroneJobs;

import com.edupack.Payroll.context.Models.HumanResourcePayrollPayPeriod;
import com.edupack.Payroll.context.Repositories.HumanResourcePayrollPayPeriodRepository;
import com.edupack.Payroll.context.services.HumanResourcePayrollCalculationService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import java.time.LocalDate;

@Component
public class HumanResourcePayrollProcessorCroneJob {

    private static final Logger log = LoggerFactory.getLogger(HumanResourcePayrollProcessorCroneJob.class);

    private final HumanResourcePayrollCalculationService payrollCalculationService;
    private final HumanResourcePayrollPayPeriodRepository payPeriodRepository;

    public HumanResourcePayrollProcessorCroneJob(HumanResourcePayrollCalculationService payrollCalculationService, HumanResourcePayrollPayPeriodRepository payPeriodRepository) {
        this.payrollCalculationService = payrollCalculationService;
        this.payPeriodRepository = payPeriodRepository;
    }

    // Run every second
    // @Scheduled(cron = "0/1 * * * * ?")
    // Run every 2 seconds
    // @Scheduled(cron = "0/2 * * * * ?")
    // Run every hour at the start of the hour
    // @Scheduled(cron = "0 0 * * * ?")
    // Run every 5 hours at the start of the 5th hour
    // @Scheduled(cron = "0 0 0/5 * * ?")
    // Run at a specific date and time (e.g., 8:30 AM on December 15th)
    // @Scheduled(cron = "0 30 8 15 12 ?")
    // Example: Run on the 25th of every month at 2 AM.
    @Scheduled(cron = "0 0 2 25 * *")
    @Scheduled(cron = "0 * * * * ?") // This cron expression means "every minute"
    public void runMonthlyPayroll() {
        log.info("Starting scheduled monthly payroll processing...");
        try {
            // Find the current active pay period.
            // The logic here depends on your business rules. For example, find the period
            // where today's date is the payDate.
            LocalDate today = LocalDate.now();
            HumanResourcePayrollPayPeriod currentPayPeriod = payPeriodRepository.findByPayDate(today)
                    .orElse(null); // Or find by endDate, etc.

            if (currentPayPeriod != null) {
                log.info("Found active pay period ending on {}. Starting payroll generation.", currentPayPeriod.getEndDate());
                payrollCalculationService.generatePayrollForPayPeriod(currentPayPeriod);
                log.info("Successfully completed payroll processing for pay period ending on {}.", currentPayPeriod.getEndDate());
            } else {
                log.warn("No active pay period found for today's date: {}. Skipping payroll run.", today);
            }
        } catch (Exception e) {
            log.error("A critical error occurred during scheduled payroll processing.", e);
            // Here you should also add alerting logic (e.g., send an email to admins).
        }
    }
}