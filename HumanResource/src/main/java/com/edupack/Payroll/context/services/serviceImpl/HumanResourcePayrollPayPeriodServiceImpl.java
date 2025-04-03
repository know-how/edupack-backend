package com.edupack.Payroll.context.services.serviceImpl;

import com.edupack.Payroll.context.Models.HumanResourcePayrollPayPeriod;
import com.edupack.Payroll.context.Repositories.HumanResourcePayrollPayPeriodRepository;
import com.edupack.Payroll.context.services.HumanResourcePayrollPayPeriodService;
import com.edupack.Payroll.context.services.commands.CreatePayPeriod;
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
public class HumanResourcePayrollPayPeriodServiceImpl extends DomainServiceImpl<HumanResourcePayrollPayPeriod, CreatePayPeriod,CreatePayPeriod> implements
        HumanResourcePayrollPayPeriodService {

    private final HumanResourcePayrollPayPeriodRepository humanResourcePayrollPayPeriodRepository;

    public HumanResourcePayrollPayPeriodServiceImpl(HumanResourcePayrollPayPeriodRepository humanResourcePayrollPayPeriodRepository) {
        super(humanResourcePayrollPayPeriodRepository);
        this.humanResourcePayrollPayPeriodRepository = humanResourcePayrollPayPeriodRepository;
    }

    @Override
    protected Class<HumanResourcePayrollPayPeriod> getEntityClass() {
        return null;
    }

    @Override
    public HumanResourcePayrollPayPeriod create(CreatePayPeriod createPayPeriod) {
        try{
            val period = HumanResourcePayrollPayPeriod.fromCommand(createPayPeriod);
            return humanResourcePayrollPayPeriodRepository.save(period);
        } catch (RuntimeException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public HumanResourcePayrollPayPeriod update(CreatePayPeriod createPayPeriod) {
        try{
            val period = findById(createPayPeriod.getId());
            period.update(createPayPeriod);
            return humanResourcePayrollPayPeriodRepository.save(period);
        } catch (RuntimeException e) {
            throw new RuntimeException(e);
        }
    }
}
