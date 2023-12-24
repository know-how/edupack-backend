package com.edupack.Payroll.context.services.serviceImpl;

import com.edupack.Hr.context.services.HumanResourceEmployeeBaseSalaryService;
import com.edupack.Hr.context.services.HumanResourceEmployeeService;
import com.edupack.Payroll.context.Models.HumanResourcePayroll;
import com.edupack.Payroll.context.Repositories.HumanResourcePayrollRepository;
import com.edupack.Payroll.context.services.HumanResourcePayrollDeductionService;
import com.edupack.Payroll.context.services.HumanResourcePayrollEarningService;
import com.edupack.Payroll.context.services.HumanResourcePayrollService;
import com.edupack.Payroll.context.services.commands.CreatePayroll;
import com.edupack.commons.exceptions.InvalidRequestException;
import com.edupack.commons.service.DomainServiceImpl;
import lombok.val;
import org.springframework.stereotype.Service;

import java.util.Date;

/**
 * @author knowhow
 * @Project edupack-backend
 * @Package com.edupack.Payroll.context.services.serviceImpl
 * @Date 27/09/2023
 */
@Service
public class HumanResourcePayrollServiceImpl extends DomainServiceImpl<HumanResourcePayroll, CreatePayroll,CreatePayroll> implements
        HumanResourcePayrollService {

    private final HumanResourcePayrollRepository humanResourcePayrollRepository;
    private final HumanResourceEmployeeBaseSalaryService humanResourceEmployeeBaseSalaryService;

    private final HumanResourcePayrollDeductionService humanResourcePayrollDeductionsService;

    private final HumanResourcePayrollEarningService humanResourcePayrollEarningService;
    private final HumanResourceEmployeeService humanResourceEmployeeService;

    public HumanResourcePayrollServiceImpl(HumanResourcePayrollRepository humanResourcePayrollRepository, HumanResourceEmployeeBaseSalaryService humanResourceEmployeeBaseSalaryService, HumanResourcePayrollDeductionService humanResourcePayrollDeductionService, HumanResourcePayrollEarningService humanResourcePayrollEarningService, HumanResourceEmployeeService humanResourceEmployeeService) {
        super(humanResourcePayrollRepository);
        this.humanResourcePayrollRepository = humanResourcePayrollRepository;
        this.humanResourceEmployeeBaseSalaryService = humanResourceEmployeeBaseSalaryService;
        this.humanResourcePayrollDeductionsService = humanResourcePayrollDeductionService;
        this.humanResourcePayrollEarningService = humanResourcePayrollEarningService;
        this.humanResourceEmployeeService = humanResourceEmployeeService;
    }

    @Override
    public HumanResourcePayroll create(CreatePayroll createPayroll) {
       try {
           val baseSalary = humanResourceEmployeeBaseSalaryService.findById(createPayroll.getBaseSalary());
           val employee = humanResourceEmployeeService.findById(createPayroll.getEmployee());
           val earnings = humanResourcePayrollEarningService.getEarningsByIds(createPayroll.getEarnings());
           val deductions = humanResourcePayrollDeductionsService.getDeductionsByIds(createPayroll.getDeductions());
            if (humanResourcePayrollRepository.existsByBaseSalaryAndEmployeeAndCreatedDate(baseSalary,employee,new Date())){
                throw new InvalidRequestException("Record already exists");
            }
            val payroll = HumanResourcePayroll.fromCommand(createPayroll);
            payroll.setEarnings(earnings);
            payroll.setDeductions(deductions);
            payroll.setBaseSalary(baseSalary);
            payroll.setEmployee(employee);
            return humanResourcePayrollRepository.save(payroll);
       }catch (Exception ex){
           throw new InvalidRequestException("Error creating record "+ ex);
       }
    }

    @Override
    public HumanResourcePayroll update(CreatePayroll createPayroll) {
        return null;
    }

    @Override
    protected Class<HumanResourcePayroll> getEntityClass() {
        return null;
    }
}
