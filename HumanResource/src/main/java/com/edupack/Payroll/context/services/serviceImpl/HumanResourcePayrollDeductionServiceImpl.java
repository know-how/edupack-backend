package com.edupack.Payroll.context.services.serviceImpl;

import com.edupack.Hr.context.Models.HumanResourceEmployee;
import com.edupack.Hr.context.Repositories.HumanResourceEmployeeRepository;
import com.edupack.Payroll.context.Models.HumanResourcePayrollDeduction;
import com.edupack.Payroll.context.Repositories.HumanResourcePayrollDeductionRepository;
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

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Optional;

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

    public HumanResourcePayrollDeductionServiceImpl(HumanResourcePayrollDeductionRepository humanResourcePayrollDeductionRepository, HumanResourcePayrollPayComponentRepository humanResourcePayrollPayComponentRepository, 
                                                    HumanResourceEmployeeRepository humanResourceEmployeeRepository) {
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
            val employee = humanResourceEmployeeRepository.findById(createPayrollDeductions.getEmployeeId())
                    .orElseThrow(() -> new InvalidRequestException("employee not found"));

            val component = humanResourcePayrollPayComponentRepository.findById(createPayrollDeductions.getComponentId())
                    .orElseThrow(() -> new InvalidRequestException("component not found"));

            deduction.setPayComponent(component);
            deduction.setEmployee(employee);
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
//            val component = humanResourcePayrollPayComponentRepository.findById(createPayrollDeductions.getComponentId())
//                    .orElseThrow(() -> new InvalidRequestException("component not found"));

//            deduction.setPayComponent(component);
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
    public void createBatchEmployee(BatchEmployee batchEmployee) {
        try{
            val targetEmployees =humanResourceEmployeeRepository.findAllByIdIn(batchEmployee.getEmployeeIds());
            val payComponent = humanResourcePayrollPayComponentRepository.findById(batchEmployee.getPayComponentId())
                    .orElseThrow(() -> new InvalidRequestException("component not found"));

            CreatePayrollDeduction newDeduction = new CreatePayrollDeduction();
            newDeduction.setAmount(batchEmployee.getAmount());
            newDeduction.setStartDate(batchEmployee.getStartDate());
            newDeduction.setEndDate(batchEmployee.getEndDate());
            newDeduction.setIsRecurring(batchEmployee.getIsRecurring());

            BatchEmployeeResponse response = new BatchEmployeeResponse();
            if (targetEmployees.size() != batchEmployee.getEmployeeIds().size()) {
                // This indicates one or more provided employee IDs were invalid.
                // You might want to throw an exception for this case.
                throw new InvalidRequestException("One or more employee were not found.");
            }
            List<HumanResourcePayrollDeduction> deductionsToCreate = new ArrayList<>();

            for (HumanResourceEmployee employee : targetEmployees) {
                // IMPORTANT: Check if the employee already has this deduction to prevent duplicates.
                boolean alreadyHasDeduction = humanResourcePayrollDeductionsRepository.existsByEmployeeAndPayComponent(employee, payComponent);
                if (alreadyHasDeduction) {
                    Optional<HumanResourcePayrollDeduction> humanResourcePayrollDeduction = humanResourcePayrollDeductionsRepository.findByEmployeeAndPayComponent(employee, payComponent);
                    if (humanResourcePayrollDeduction.isPresent()){
                        val data =humanResourcePayrollDeduction.get();
                        if (data.isDeleted()){
                            data.update(newDeduction);
                            data.setDeleted(false);
                            humanResourcePayrollDeductionsRepository.save(data);
                        }else {
                            continue;
                        }
                    }
                    // You can choose to skip, or throw an error. Skipping is often friendlier.
                    continue;
                }

                HumanResourcePayrollDeduction newDeductionToSave = HumanResourcePayrollDeduction.fromCommand(newDeduction);
                newDeductionToSave.setEmployee(employee);
                newDeductionToSave.setPayComponent(payComponent);

                deductionsToCreate.add(newDeductionToSave);
            }
            // 4. Save all the new deduction records in a single batch operation.
            humanResourcePayrollDeductionsRepository.saveAll(deductionsToCreate);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public void removeBatchEmployee(Long componentId, List<Long> batchEmployee) {
        try{
            val targetEmployees =humanResourceEmployeeRepository.findAllByIdIn(batchEmployee);
            val payComponent = humanResourcePayrollPayComponentRepository.findById(componentId)
                    .orElseThrow(() -> new InvalidRequestException("component not found"));

            List<HumanResourcePayrollDeduction> deductionsToRemove = new ArrayList<>();

            for (HumanResourceEmployee employee : targetEmployees) {
                // IMPORTANT: Check if the employee already has this deduction to prevent duplicates.
                boolean alreadyHasDeduction = humanResourcePayrollDeductionsRepository.existsByEmployeeAndPayComponentAndDeletedIsTrue(employee, payComponent);
                if (alreadyHasDeduction) {
                    // You can choose to skip, or throw an error. Skipping is often friendlier.
                    continue;
                }

                Optional<HumanResourcePayrollDeduction> humanResourcePayrollDeduction = humanResourcePayrollDeductionsRepository.findByEmployeeAndPayComponent(employee, payComponent);

                if (humanResourcePayrollDeduction.isPresent()){
                    val data = humanResourcePayrollDeduction.get();
                    data.setDeleted(true);
                    deductionsToRemove.add(data);
                }
            }
            // 4. Save all the new deduction records in a single batch operation.
            humanResourcePayrollDeductionsRepository.saveAll(deductionsToRemove);

        }catch (Exception ex){
            throw new RuntimeException(ex);
        }
    }

    @Override
    public Collection<HumanResourceEmployee> getEmployeesByPayComponent(Long payComponentId) {
        val payComponent = humanResourcePayrollPayComponentRepository.findById(payComponentId)
                .orElseThrow(() -> new InvalidRequestException("component not found"));
        System.out.println(humanResourcePayrollDeductionsRepository.findDistinctEmployeesByPayComponent(payComponent));
        return humanResourcePayrollDeductionsRepository.findDistinctEmployeesByPayComponent(payComponent);
    }

    @Override
    public HumanResourcePayrollDeduction getByEmployeeAndComponent(Long componentId, Long employeeId) {
        val employee =  humanResourceEmployeeRepository.findById(employeeId)
                .orElseThrow(() -> new InvalidRequestException("employee not found"));
        val payComponent = humanResourcePayrollPayComponentRepository.findById(componentId)
                .orElseThrow(() -> new InvalidRequestException("component not found"));

        return humanResourcePayrollDeductionsRepository.findByEmployeeAndPayComponent(employee, payComponent).orElse(null);
    }
}
