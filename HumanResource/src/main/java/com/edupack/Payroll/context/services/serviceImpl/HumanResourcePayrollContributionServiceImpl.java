package com.edupack.Payroll.context.services.serviceImpl;

import com.edupack.Payroll.context.Models.HumanResourcePayrollContribution;
import com.edupack.Payroll.context.Repositories.HumanResourcePayrollContributionRepository;
//import com.edupack.Payroll.context.Repositories.HumanResourcePayrollContributionTypeRepository;
import com.edupack.Payroll.context.Repositories.HumanResourcePayrollPayComponentRepository;
import com.edupack.Payroll.context.services.HumanResourcePayrollContributionService;
import com.edupack.Payroll.context.services.commands.CreateContribution;
import com.edupack.commons.exceptions.InvalidRequestException;
import com.edupack.commons.service.DomainServiceImpl;
import lombok.val;
import org.springframework.stereotype.Service;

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
//    private final HumanResourcePayrollContributionTypeRepository humanResourcePayrollContributionTypeRepository;

    public HumanResourcePayrollContributionServiceImpl(HumanResourcePayrollContributionRepository humanResourcePayrollContributionRepository, HumanResourcePayrollPayComponentRepository humanResourcePayrollPayComponentRepository/*, HumanResourcePayrollContributionTypeRepository humanResourcePayrollContributionTypeRepository*/) {
        super(humanResourcePayrollContributionRepository);
        this.humanResourcePayrollContributionRepository = humanResourcePayrollContributionRepository;
//        this.humanResourcePayrollContributionTypeRepository = humanResourcePayrollContributionTypeRepository;
        this.humanResourcePayrollPayComponentRepository = humanResourcePayrollPayComponentRepository;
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
            contribution.setPayComponent(component);
            return humanResourcePayrollContributionRepository.save(contribution);
        } catch (RuntimeException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public HumanResourcePayrollContribution update(CreateContribution createContribution) {
        try{
            val contribution = findById(createContribution.getId());
            val component = humanResourcePayrollPayComponentRepository.findById(createContribution.getComponentId())
                    .orElseThrow(() -> new InvalidRequestException("component not found"));
//            val contributionType = humanResourcePayrollContributionTypeRepository.findById(createContribution.getContributionType())
//                    .orElseThrow(()->new InvalidRequestException("Contribution Type not found"));
//            contribution.setContributionType(contributionType);
            contribution.setPayComponent(component);
            contribution.update(createContribution);
            return humanResourcePayrollContributionRepository.save(contribution);
        } catch (RuntimeException e) {
            throw new RuntimeException(e);
        }
    }
}
