package com.edupack.CroneJobs;

import com.edupack.Hr.context.Models.HumanResourceEmployee;
import com.edupack.Hr.context.Repositories.HumanResourceEmployeeRepository;
import com.edupack.Hr.context.services.HumanResourceEmployeeService;
import com.edupack.Leave.context.Models.HumanResourceLeaveAccrual;
import com.edupack.Leave.context.services.HumanResourceLeaveAccrualService;
import com.edupack.Leave.context.services.commands.CreateLeaveAccrual;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.util.Date;
import java.util.Collection;
import java.util.Date;
import java.util.Optional;

/**
 * @author knowhow
 * @Project edupack-backend
 * @Package com.edupack.CroneJobs
 * @Date 15/09/2023
 */
@Component
@Slf4j
public class HumanResourceLeaveAccrualCroneJob {
    public final HumanResourceEmployeeService humanResourceEmployeeService;
    public final HumanResourceLeaveAccrualService humanResourceLeaveAccrualService;

    protected final HumanResourceEmployeeRepository humanResourceEmployeeRepository;
    public HumanResourceLeaveAccrualCroneJob(HumanResourceEmployeeService humanResourceEmployeeService, HumanResourceLeaveAccrualService humanResourceLeaveAccrualService, HumanResourceEmployeeRepository humanResourceEmployeeRepository) {
        this.humanResourceEmployeeService = humanResourceEmployeeService;
        this.humanResourceLeaveAccrualService = humanResourceLeaveAccrualService;
        this.humanResourceEmployeeRepository = humanResourceEmployeeRepository;
    }

//    @Scheduled(cron = "0 0 8 * * ?" ,zone = ) // Runs every day at 8:00 AM
//    @Scheduled(cron = "30 9 15 * ?",zone = "") ///At 6 p.m. on the last day of every month:
//    @Scheduled(cron = "* * * * * *") //Every five minutes starting at 1 p.m. and ending at 1:55 p.m. and then starting at 6 p.m. and ending at 6:55 p.m., every day:
    public void IncrementEmployeeLeaveDays() {
        Collection<HumanResourceEmployee> employees = humanResourceEmployeeService.findAllAndDeletedIsFalse();
        employees.stream().toList().forEach(employee->{
            HumanResourceEmployee humanResourceEmployee = employee;
//            humanResourceEmployeeRepository.save(humanResourceEmployee);
            CreateLeaveAccrual createLeaveAccrual = new CreateLeaveAccrual();
            createLeaveAccrual.setEmployee(employee.getId());
            createLeaveAccrual.setAccrualDate(LocalDate.now());
            createLeaveAccrual.setAccrualDays(1.0);
            Optional<HumanResourceLeaveAccrual> leaveAccrual = humanResourceLeaveAccrualService.findByEmployeeId(employee.getId());
//            val leaveAccrual = humanResourceLeaveAccrualService.findById(1);


            if(leaveAccrual.isEmpty()){
                System.out.println("It is empty "+leaveAccrual);
                humanResourceLeaveAccrualService.create(createLeaveAccrual);
            }else {
                System.out.println("It is not empty "+leaveAccrual);
                humanResourceLeaveAccrualService.update(createLeaveAccrual);
            }
        });
        // Task logic goes here
        System.out.println("Cron job executed!");
    }
}