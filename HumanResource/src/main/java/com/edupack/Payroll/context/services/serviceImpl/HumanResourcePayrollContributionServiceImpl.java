package com.edupack.Payroll.context.services.serviceImpl;

import com.edupack.Hr.context.Models.HumanResourceEmployee;
import com.edupack.Hr.context.Repositories.HumanResourceEmployeeRepository;
import com.edupack.Payroll.context.Models.HumanResourcePayrollContribution;
import com.edupack.Payroll.context.Repositories.HumanResourcePayrollContributionRepository;
//import com.edupack.Payroll.context.Repositories.HumanResourcePayrollContributionTypeRepository;
import com.edupack.Payroll.context.Repositories.HumanResourcePayrollPayComponentRepository;
import com.edupack.Payroll.context.services.HumanResourcePayrollContributionService;
import com.edupack.Payroll.context.services.commands.BatchEmployee;
import com.edupack.Payroll.context.services.commands.BatchEmployeeResponse;
import com.edupack.Payroll.context.services.commands.CreateContribution;
import com.edupack.commons.exceptions.InvalidRequestException;
import com.edupack.commons.service.DomainServiceImpl;
import jakarta.transaction.Transactional;
import lombok.val;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Optional;

/**
 * @Author : Knowleldge Kwaramba
 * @Project : edupack-backend
 * @Package : com.edupack.Payroll.context.services.serviceImpl
 * @DATE : 01/23/2025
 */
@Service
public class HumanResourcePayrollContributionServiceImpl extends DomainServiceImpl<HumanResourcePayrollContribution, CreateContribution,CreateContribution> implements
        HumanResourcePayrollContributionService {
    private final HumanResourcePayrollContributionRepository humanResourcePayrollContributionRepository;
    private final HumanResourcePayrollPayComponentRepository humanResourcePayrollPayComponentRepository;
    private final HumanResourceEmployeeRepository humanResourceEmployeeRepository;
//    private final HumanResourcePayrollContributionTypeRepository humanResourcePayrollContributionTypeRepository;

    public HumanResourcePayrollContributionServiceImpl(HumanResourcePayrollContributionRepository humanResourcePayrollContributionRepository, HumanResourcePayrollPayComponentRepository humanResourcePayrollPayComponentRepository, HumanResourceEmployeeRepository humanResourceEmployeeRepository/*, HumanResourcePayrollContributionTypeRepository humanResourcePayrollContributionTypeRepository*/) {
        super(humanResourcePayrollContributionRepository);
        this.humanResourcePayrollContributionRepository = humanResourcePayrollContributionRepository;
//        this.humanResourcePayrollContributionTypeRepository = humanResourcePayrollContributionTypeRepository;
        this.humanResourcePayrollPayComponentRepository = humanResourcePayrollPayComponentRepository;
        this.humanResourceEmployeeRepository = humanResourceEmployeeRepository;
    }

    @Override
    protected Class<HumanResourcePayrollContribution> getEntityClass() {
        return null;
    }

    @Override
    public HumanResourcePayrollContribution create(CreateContribution createContribution) {
        try{
            val contribution = HumanResourcePayrollContribution.fromCommand(createContribution);
            val component = humanResourcePayrollPayComponentRepository.findById(createContribution.getComponentId())
                    .orElseThrow(() -> new InvalidRequestException("component not found"));
//            val contributionType = humanResourcePayrollContributionTypeRepository.findById(createContribution.getContributionType())
//                    .orElseThrow(()->new InvalidRequestException("Contribution Type not found"));
//            contribution.setContributionType(contributionType);
            val employee = humanResourceEmployeeRepository.findById(createContribution.getEmployeeId())
                    .orElseThrow(() -> new InvalidRequestException("employee not found"));

            contribution.setPayComponent(component);
            contribution.setEmployee(employee);
            return humanResourcePayrollContributionRepository.save(contribution);
        } catch (RuntimeException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public HumanResourcePayrollContribution update(CreateContribution createContribution) {
        try{
            val contribution = findById(createContribution.getId());
//            val component = humanResourcePayrollPayComponentRepository.findById(createContribution.getComponentId())
//                    .orElseThrow(() -> new InvalidRequestException("component not found"));
//            val contributionType = humanResourcePayrollContributionTypeRepository.findById(createContribution.getContributionType())
//                    .orElseThrow(()->new InvalidRequestException("Contribution Type not found"));
//            contribution.setContributionType(contributionType);
//            contribution.setPayComponent(component);
            contribution.update(createContribution);
            return humanResourcePayrollContributionRepository.save(contribution);
        } catch (RuntimeException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public List<HumanResourcePayrollContribution> getContributionsByIds(List<Long> id) {
        try{
            return humanResourcePayrollContributionRepository.findByIdIn(id);
        }catch (Exception ex){
            throw new InvalidRequestException("Failed to get list of contributions");
        }
    }

    @Override
    @Transactional
    public void createBatchEmployee(BatchEmployee batchEmployee) {
        try{
            val targetEmployees =humanResourceEmployeeRepository.findAllByIdIn(batchEmployee.getEmployeeIds());
            val payComponent = humanResourcePayrollPayComponentRepository.findById(batchEmployee.getPayComponentId())
                    .orElseThrow(() -> new InvalidRequestException("component not found"));

            CreateContribution newContribution = new CreateContribution();
            newContribution.setEmployeeAmount(batchEmployee.getAmount());
            newContribution.setCompanyAmount(batchEmployee.getCompanyAmount());
            newContribution.setStartDate(batchEmployee.getStartDate());
            newContribution.setEndDate(batchEmployee.getEndDate());
            newContribution.setIsRecurring(batchEmployee.getIsRecurring());

            BatchEmployeeResponse response = new BatchEmployeeResponse();
            if (targetEmployees.size() != batchEmployee.getEmployeeIds().size()) {
                // This indicates one or more provided employee IDs were invalid.
                // You might want to throw an exception for this case.
                throw new InvalidRequestException("One or more employee were not found.");
            }
            List<HumanResourcePayrollContribution> contributionsToCreate = new ArrayList<>();

            for (HumanResourceEmployee employee : targetEmployees) {
                // IMPORTANT: Check if the employee already has this deduction to prevent duplicates.
                boolean alreadyHasContribution = humanResourcePayrollContributionRepository.existsByEmployeeAndPayComponent(employee, payComponent);
                if (alreadyHasContribution) {
                    Optional<HumanResourcePayrollContribution> humanResourcePayrollContribution = humanResourcePayrollContributionRepository.findByEmployeeAndPayComponent(employee, payComponent);
                    if (humanResourcePayrollContribution.isPresent()){
                        val data =humanResourcePayrollContribution.get();
                        if (data.isDeleted()){
                            data.update(newContribution);
                            data.setDeleted(false);
                            humanResourcePayrollContributionRepository.save(data);
                        }else {
                            continue;
                        }
                    }
                    // You can choose to skip, or throw an error. Skipping is often friendlier.
                    continue;
                }

                HumanResourcePayrollContribution newContributionToSave = HumanResourcePayrollContribution.fromCommand(newContribution);
                newContributionToSave.setEmployee(employee);
                newContributionToSave.setPayComponent(payComponent);


                contributionsToCreate.add(newContributionToSave);
            }
            // 4. Save all the new deduction records in a single batch operation.
            humanResourcePayrollContributionRepository.saveAll(contributionsToCreate);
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

            List<HumanResourcePayrollContribution> contributionsToRemove = new ArrayList<>();

            for (HumanResourceEmployee employee : targetEmployees) {
                // IMPORTANT: Check if the employee already has this deduction to prevent duplicates.
                boolean alreadyHasContribution = humanResourcePayrollContributionRepository.existsByEmployeeAndPayComponentAndDeletedIsTrue(employee, payComponent);
                if (alreadyHasContribution) {
                    // You can choose to skip, or throw an error. Skipping is often friendlier.
                    continue;
                }

                Optional<HumanResourcePayrollContribution> humanResourcePayrollContribution = humanResourcePayrollContributionRepository.findByEmployeeAndPayComponent(employee, payComponent);

                if (humanResourcePayrollContribution.isPresent()){
                    val data = humanResourcePayrollContribution.get();
                    data.setDeleted(true);
                    contributionsToRemove.add(data);
                }
            }
            // 4. Save all the new deduction records in a single batch operation.
            humanResourcePayrollContributionRepository.saveAll(contributionsToRemove);

        }catch (Exception ex){
            throw new RuntimeException(ex);
        }
    }

    @Override
    public Collection<HumanResourceEmployee> getEmployeesByPayComponent(Long payComponentId) {
        val payComponent = humanResourcePayrollPayComponentRepository.findById(payComponentId)
                .orElseThrow(() -> new InvalidRequestException("component not found"));

        return humanResourcePayrollContributionRepository.findDistinctEmployeesByPayComponent(payComponent);
    }

    @Override
    public HumanResourcePayrollContribution getByEmployeeAndComponent(Long componentId, Long employeeId) {
        val employee =  humanResourceEmployeeRepository.findById(employeeId)
                .orElseThrow(() -> new InvalidRequestException("employee not found"));
        val payComponent = humanResourcePayrollPayComponentRepository.findById(componentId)
                .orElseThrow(() -> new InvalidRequestException("component not found"));

        return humanResourcePayrollContributionRepository.findByEmployeeAndPayComponent(employee, payComponent).orElse(null);
    }
}
