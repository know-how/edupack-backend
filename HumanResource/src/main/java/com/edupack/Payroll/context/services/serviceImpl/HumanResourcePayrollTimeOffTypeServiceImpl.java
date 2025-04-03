package com.edupack.Payroll.context.services.serviceImpl;

import com.edupack.Payroll.context.Models.HumanResourcePayrollTimeOffType;
import com.edupack.Payroll.context.Repositories.HumanResourcePayrollTimeOffTypeRepository;
import com.edupack.Payroll.context.services.HumanResourcePayrollTimeOffTypeService;
import com.edupack.Payroll.context.services.commands.CreateTimeOff;
import com.edupack.Payroll.context.services.commands.CreateTimeOffType;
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
public class HumanResourcePayrollTimeOffTypeServiceImpl extends DomainServiceImpl<HumanResourcePayrollTimeOffType, CreateTimeOffType,CreateTimeOffType>
implements HumanResourcePayrollTimeOffTypeService {
    private final HumanResourcePayrollTimeOffTypeRepository humanResourcePayrollTimeOffTypeRepository;
    public HumanResourcePayrollTimeOffTypeServiceImpl(HumanResourcePayrollTimeOffTypeRepository humanResourcePayrollTimeOffTypeRepository) {
        super(humanResourcePayrollTimeOffTypeRepository);
        this.humanResourcePayrollTimeOffTypeRepository = humanResourcePayrollTimeOffTypeRepository;
    }

    @Override
    protected Class<HumanResourcePayrollTimeOffType> getEntityClass() {
        return null;
    }

    @Override
    public HumanResourcePayrollTimeOffType create(CreateTimeOffType createTimeOffType) {
        try{
            if (humanResourcePayrollTimeOffTypeRepository.existsByName(createTimeOffType.getName())) {
                throw new InvalidRequestException("Time Off Type already exists");
            }
            val timeOffType = HumanResourcePayrollTimeOffType.fromCommand(createTimeOffType);
            return humanResourcePayrollTimeOffTypeRepository.save(timeOffType);

        } catch (RuntimeException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public HumanResourcePayrollTimeOffType update(CreateTimeOffType createTimeOffType) {
        try{
            if (humanResourcePayrollTimeOffTypeRepository.existsByNameAndIdIsNot(createTimeOffType.getName(), createTimeOffType.getId())) {
                throw new InvalidRequestException("Time Off Type already exists");
            }
            val timeOffType = findById(createTimeOffType.getId());
            timeOffType.update(createTimeOffType);
            return humanResourcePayrollTimeOffTypeRepository.save(timeOffType);

        } catch (RuntimeException e) {
            throw new RuntimeException(e);
        }
    }
}
