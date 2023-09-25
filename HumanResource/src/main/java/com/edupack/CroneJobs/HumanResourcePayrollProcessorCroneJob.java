package com.edupack.CroneJobs;

import com.edupack.Hr.context.services.HumanResourceEmployeeService;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

/**
 * @author knowhow
 * @Project edupack-backend
 * @Package com.edupack.CroneJobs
 * @Date 25/09/2023
 */
@Component
public class HumanResourcePayrollProcessorCroneJob {

    public final HumanResourceEmployeeService humanResourceEmployeeService;

    public HumanResourcePayrollProcessorCroneJob(HumanResourceEmployeeService humanResourceEmployeeService) {
        this.humanResourceEmployeeService = humanResourceEmployeeService;
    }

    @Scheduled(cron = "* * * * * *") //Every five minutes starting at 1 p.m. and ending at 1:55 p.m. and then starting at 6 p.m. and ending at 6:55 p.m., every day:
    public void EmployeePayrollProcessing() {

    }
}
