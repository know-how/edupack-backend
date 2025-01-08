package com.edupack.CroneJobs;

import com.edupack.Hr.context.Models.HumanResourceEmployeeBaseSalary;
import com.edupack.Hr.context.services.HumanResourceEmployeeService;
import com.edupack.Payroll.context.Models.HumanResourcePayroll;
import com.edupack.Payroll.context.Repositories.HumanResourcePayrollRepository;
import com.edupack.Payroll.context.services.HumanResourcePayrollService;
import com.edupack.Payroll.context.services.commands.CreatePayroll;
import com.edupack.commons.exceptions.InvalidRequestException;
import com.edupack.enums.PayrollStatus;
import lombok.val;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Optional;

/**
 * @author knowhow
 * @Project edupack-backend
 * @Package com.edupack.CroneJobs
 * @Date 25/09/2023
 */
@Component
public class HumanResourcePayrollProcessorCroneJob {

    public final HumanResourceEmployeeService humanResourceEmployeeService;
    private final HumanResourcePayrollRepository humanResourcePayrollRepository;

    public HumanResourcePayrollProcessorCroneJob(HumanResourceEmployeeService humanResourceEmployeeService, HumanResourcePayrollRepository humanResourcePayrollRepository) {
        this.humanResourceEmployeeService = humanResourceEmployeeService;
        this.humanResourcePayrollRepository = humanResourcePayrollRepository;
    }

    //@Scheduled(cron = "* * * * * *") //Every five minutes starting at 1 p.m. and ending at 1:55 p.m. and then starting at 6 p.m. and ending at 6:55 p.m., every day:
    public void EmployeePayrollProcessing() {
        try{
            val employees =humanResourceEmployeeService.findAll();
            List<Long> earningsIds = new ArrayList<>();
            List<Long> deductionsIds = new ArrayList<>();
            List<BigDecimal> deductions = new ArrayList<>();
            List<BigDecimal> earnings = new ArrayList<>();
            employees.stream().toList().forEach(employee->{
                CreatePayroll createPayroll =new CreatePayroll();
                double baseSalary = Optional.ofNullable(employee.getBaseSalary())
                        .map(HumanResourceEmployeeBaseSalary::getSalary)
                        .orElse(0.0);
//                double salary = employee.getBaseSalary()?.getSalary() ?? 0.0;
                employee.getDeductions().forEach(deduction->{
                    deductionsIds.add(deduction.getId());
                    BigDecimal amount_deducted = BigDecimal.valueOf(deduction.getPercentage() * baseSalary);
                    deductions.add(amount_deducted);
                });

                employee.getEarnings().forEach(earning->{
                    deductionsIds.add(earning.getId());
                    BigDecimal amount_earned = BigDecimal.valueOf(earning.getPercentage() * baseSalary);
                    earnings.add(amount_earned);
                });
                System.out.println(baseSalary);
                if(employee.getBaseSalary() != null) {
                     val employe=humanResourceEmployeeService.findById(employee.getId());
//                     val salary = h
                    if (humanResourcePayrollRepository.existsByBaseSalaryAndEmployeeAndCreatedDate(employee.getBaseSalary(),employe,new Date())){
                        System.out.println("Already exists");
                    }
                    BigDecimal netSalary = BigDecimal.valueOf(baseSalary)
                            .add(BigDecimal.valueOf(earnings.stream().mapToDouble(BigDecimal::doubleValue).sum()))
                            .subtract(BigDecimal.valueOf(deductions.stream().mapToDouble(BigDecimal::doubleValue).sum()));
                    createPayroll.setStatus(PayrollStatus.PENDING);
                    createPayroll.setBaseSalary(employee.getBaseSalary().getId());
                    createPayroll.setDeductions(deductionsIds);
                    createPayroll.setEmployee(employee.getId());
                    createPayroll.setEarnings(earningsIds);
                    createPayroll.setNetSalary(netSalary.doubleValue());
                    val payroll = HumanResourcePayroll.fromCommand(createPayroll);
                    humanResourcePayrollRepository.save(payroll);

                    System.out.println(createPayroll);
                }else {
//                    System.out.println("Cannot create payroll for employee :"+ employee.getFirstname()+" "+employee.getLastname()+", because no baseSalary have been set. skipped to next employee");
                }
            });
        }catch (Exception ex){
            throw new InvalidRequestException("Error preparing payroll "+ex);
        }
    }
}
