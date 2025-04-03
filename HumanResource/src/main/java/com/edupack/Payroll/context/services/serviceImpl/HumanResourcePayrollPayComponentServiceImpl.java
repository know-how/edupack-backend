package com.edupack.Payroll.context.services.serviceImpl;

import com.edupack.Payroll.context.Models.HumanResourcePayrollPayComponent;
import com.edupack.Payroll.context.Repositories.HumanResourcePayrollPayComponentRepository;
import com.edupack.Payroll.context.services.HumanResourcePayrollPayComponentService;
import com.edupack.Payroll.context.services.commands.CreatePayComponent;
import com.edupack.commons.exceptions.InvalidRequestException;
import com.edupack.commons.service.DomainServiceImpl;
import lombok.val;
import org.springframework.stereotype.Service;

/**
 * @Author : Knowleldge Kwaramba
 * @Project : edupack-backend
 * @Package : com.edupack.Payroll.context.services.serviceImpl
 * @DATE : 01/22/2025
 */
@Service
public class HumanResourcePayrollPayComponentServiceImpl extends DomainServiceImpl<HumanResourcePayrollPayComponent, CreatePayComponent,CreatePayComponent> implements
        HumanResourcePayrollPayComponentService {
    private final HumanResourcePayrollPayComponentRepository humanResourcePayrollPayComponentRepository;

    public HumanResourcePayrollPayComponentServiceImpl(HumanResourcePayrollPayComponentRepository humanResourcePayrollPayComponentRepository) {
        super(humanResourcePayrollPayComponentRepository);
        this.humanResourcePayrollPayComponentRepository = humanResourcePayrollPayComponentRepository;
    }

    @Override
    protected Class<HumanResourcePayrollPayComponent> getEntityClass() {
        return null;
    }

    @Override
    public HumanResourcePayrollPayComponent create(CreatePayComponent createPayComponent) {
        try{
            if (humanResourcePayrollPayComponentRepository.existsByName(createPayComponent.getName())) {
                throw new InvalidRequestException("Component already exists");
            }
            val component = HumanResourcePayrollPayComponent.fromCommand(createPayComponent);
            return humanResourcePayrollPayComponentRepository.save(component);
        }catch (RuntimeException e){
            throw new RuntimeException(e);
        }
    }

    @Override
    public HumanResourcePayrollPayComponent update(CreatePayComponent createPayComponent) {
        try{
            if (humanResourcePayrollPayComponentRepository.existsByName(createPayComponent.getName())) {
                throw new InvalidRequestException("Component already exists");
            }
            val component = findById(createPayComponent.getId());
            return humanResourcePayrollPayComponentRepository.save(component);
        }catch (RuntimeException e){
            throw new RuntimeException(e);
        }
    }
}
