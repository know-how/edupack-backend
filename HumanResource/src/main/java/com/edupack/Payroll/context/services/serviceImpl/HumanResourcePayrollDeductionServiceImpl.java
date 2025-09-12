package com.edupack.Payroll.context.services.serviceImpl;

import com.edupack.Hr.context.Models.HumanResourceEmployee;
import com.edupack.Hr.context.Repositories.HumanResourceEmployeeRepository;
import com.edupack.Payroll.context.Models.HumanResourcePayrollDeduction;
import com.edupack.Payroll.context.Repositories.HumanResourcePayrollDeductionRepository;
//import com.edupack.Payroll.context.Repositories.HumanResourcePayrollDeductionTypeRepository;
import com.edupack.Payroll.context.Repositories.HumanResourcePayrollPayComponentRepository;
import com.edupack.Payroll.context.services.HumanResourcePayrollDeductionService;
import com.edupack.Payroll.context.services.commands.BatchEmployee;
import com.edupack.Payroll.context.services.commands.BatchEmployeeResponse;
import com.edupack.Payroll.context.services.commands.CreatePayrollDeduction;
import com.edupack.commons.exceptions.InvalidRequestException;
import com.edupack.commons.service.DomainServiceImpl;
import lombok.extern.slf4j.Slf4j;
import lombok.val;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * @author knowhow
 * @Project edupack-backend
 * @Package com.edupack.Payroll.context.services.serviceImpl
 * @Date 27/09/2023
 */
@Service
@Slf4j
public class HumanResourcePayrollDeductionServiceImpl extends DomainServiceImpl<HumanResourcePayrollDeduction, CreatePayrollDeduction, CreatePayrollDeduction> implements
        HumanResourcePayrollDeductionService {

    private final HumanResourcePayrollDeductionRepository humanResourcePayrollDeductionsRepository;
    private final HumanResourcePayrollPayComponentRepository humanResourcePayrollPayComponentRepository;
    private final HumanResourceEmployeeRepository humanResourceEmployeeRepository;

    public HumanResourcePayrollDeductionServiceImpl(HumanResourcePayrollDeductionRepository humanResourcePayrollDeductionRepository, HumanResourcePayrollPayComponentRepository humanResourcePayrollPayComponentRepository, HumanResourceEmployeeRepository humanResourceEmployeeRepository) {
        super(humanResourcePayrollDeductionRepository);
        this.humanResourcePayrollDeductionsRepository = humanResourcePayrollDeductionRepository;
        this.humanResourcePayrollPayComponentRepository = humanResourcePayrollPayComponentRepository;
        this.humanResourceEmployeeRepository = humanResourceEmployeeRepository;
    }

    @Override
    public HumanResourcePayrollDeduction create(CreatePayrollDeduction createPayrollDeductions) {
        try {
            val deduction = HumanResourcePayrollDeduction.fromCommand(createPayrollDeductions);
//            val deductionType = humanResourcePayrollDeductionTypeRepository.findById(createPayrollDeductions.getDeductionType())
//                    .orElseThrow(() -> new InvalidRequestException("Deduction type not found"));
//            deduction.setDeductionType(deductionType);
            val component = humanResourcePayrollPayComponentRepository.findById(createPayrollDeductions.getComponentId())
                    .orElseThrow(() -> new InvalidRequestException("component not found"));

            deduction.setPayComponent(component);
            return humanResourcePayrollDeductionsRepository.save(deduction);
        }catch (Exception ex){
            throw new InvalidRequestException("Error creating record "+ ex);
        }
    }

    @Override
    public HumanResourcePayrollDeduction update(CreatePayrollDeduction createPayrollDeductions) {
        try {
            val deduction= findById(createPayrollDeductions.getId());
//            val deductionType = humanResourcePayrollDeductionTypeRepository.findById(createPayrollDeductions.getDeductionType())
//                    .orElseThrow(() -> new InvalidRequestException("Deduction type not found"));
//            deduction.setDeductionType(deductionType);
            val component = humanResourcePayrollPayComponentRepository.findById(createPayrollDeductions.getComponentId())
                    .orElseThrow(() -> new InvalidRequestException("component not found"));

            deduction.setPayComponent(component);
            deduction.update(createPayrollDeductions);
            return humanResourcePayrollDeductionsRepository.save(deduction);
        }catch (Exception ex){
            throw new InvalidRequestException("Error updating record "+ ex);
        }
    }

    @Override
    protected Class<HumanResourcePayrollDeduction> getEntityClass() {
        return null;
    }

    @Override
    public List<HumanResourcePayrollDeduction> getDeductionsByIds(List<Long> id) {
        try{
            return humanResourcePayrollDeductionsRepository.findByIdIn(id);
        }catch (Exception ex){
            throw new InvalidRequestException("Failed to get list of deductions");
        }
    }

    @Override
    public BatchEmployeeResponse createBatchEmployee(BatchEmployee batchEmployee) {
        return null;
//        try{
//            val targetEmployees =humanResourceEmployeeRepository.findAllByIdIn(batchEmployee.getEmployeesIds());
//            if (targetEmployees.isEmpty()) {
//                return null; // No employees matched the criteria.
//            }
//            for (HumanResourceEmployee employee : targetEmployees) {
//                // OPTIONAL BUT RECOMMENDED: Check if this employee already has this specific deduction.
//                // This prevents accidentally adding duplicates.
//                boolean alreadyHasDeduction = humanResourcePayrollDeductionsRepository.existsByEmployeeAndPayComponent(employee, payComponent);
//                if (alreadyHasDeduction) {
//                    // Log a warning or skip this employee
//                    continue;
//                }
//            }
//        } catch (Exception e) {
//            throw new RuntimeException(e);
//        }
    }
}
