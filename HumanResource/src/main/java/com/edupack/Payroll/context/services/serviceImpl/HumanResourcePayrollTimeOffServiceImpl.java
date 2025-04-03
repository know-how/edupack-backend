package com.edupack.Payroll.context.services.serviceImpl;

import com.edupack.Payroll.context.Models.HumanResourcePayrollTimeOff;
import com.edupack.Payroll.context.Models.HumanResourcePayrollTimeOffType;
import com.edupack.Payroll.context.Repositories.HumanResourcePayrollTimeOffRepository;
import com.edupack.Payroll.context.Repositories.HumanResourcePayrollTimeOffTypeRepository;
import com.edupack.Payroll.context.services.HumanResourcePayrollTimeOffService;
import com.edupack.Payroll.context.services.commands.CreateTimeOff;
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
public class HumanResourcePayrollTimeOffServiceImpl extends DomainServiceImpl<HumanResourcePayrollTimeOff, CreateTimeOff,CreateTimeOff> implements
        HumanResourcePayrollTimeOffService {
    private final HumanResourcePayrollTimeOffRepository humanResourcePayrollTimeOffRepository;
    private final HumanResourcePayrollTimeOffTypeRepository humanResourcePayrollTimeOffTypeRepository;

    public HumanResourcePayrollTimeOffServiceImpl(HumanResourcePayrollTimeOffRepository humanResourcePayrollTimeOffRepository, HumanResourcePayrollTimeOffTypeRepository humanResourcePayrollTimeOffTypeRepository) {
        super(humanResourcePayrollTimeOffRepository);
        this.humanResourcePayrollTimeOffRepository = humanResourcePayrollTimeOffRepository;
        this.humanResourcePayrollTimeOffTypeRepository = humanResourcePayrollTimeOffTypeRepository;
    }

    @Override
    protected Class<HumanResourcePayrollTimeOff> getEntityClass() {
        return null;
    }

    @Override
    public HumanResourcePayrollTimeOff create(CreateTimeOff createTimeOff) {
        try{
            val timeOff = HumanResourcePayrollTimeOff.fromCommand(createTimeOff);
            val timeOffType = humanResourcePayrollTimeOffTypeRepository.findById(createTimeOff.getTimeOffTypeId())
                    .orElseThrow(() -> new IllegalArgumentException("Time Off Type not found"));
            timeOff.setTimeOffType(timeOffType);
            return humanResourcePayrollTimeOffRepository.save(timeOff);
        } catch (RuntimeException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public HumanResourcePayrollTimeOff update(CreateTimeOff createTimeOff) {
        try{
            val timeOff = findById(createTimeOff.getId());
            val timeOffType = humanResourcePayrollTimeOffTypeRepository.findById(createTimeOff.getTimeOffTypeId())
                    .orElseThrow(() -> new IllegalArgumentException("Time Off Type not found"));
            timeOff.setTimeOffType(timeOffType);
            timeOff.update(createTimeOff);
            return humanResourcePayrollTimeOffRepository.save(timeOff);
        } catch (RuntimeException e) {
            throw new RuntimeException(e);
        }
    }
}
