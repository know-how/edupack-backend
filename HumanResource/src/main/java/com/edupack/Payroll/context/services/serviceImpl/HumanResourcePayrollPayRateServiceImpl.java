package com.edupack.Payroll.context.services.serviceImpl;

import com.edupack.Payroll.context.Models.HumanResourcePayrollPayPeriod;
import com.edupack.Payroll.context.Models.HumanResourcePayrollPayRate;
import com.edupack.Payroll.context.Repositories.HumanResourcePayrollPayPeriodRepository;
import com.edupack.Payroll.context.Repositories.HumanResourcePayrollPayRateRepository;
import com.edupack.Payroll.context.services.HumanResourcePayrollPayRateService;
import com.edupack.Payroll.context.services.commands.CreatePayRate;
import com.edupack.commons.service.DomainServiceImpl;
import lombok.val;
import org.springframework.stereotype.Repository;

/**
 * @Author : Knowleldge Kwaramba
 * @Project : edupack-backend
 * @Package : com.edupack.Payroll.context.services.serviceImpl
 * @DATE : 01/22/2025
 */
@Repository
public class HumanResourcePayrollPayRateServiceImpl extends DomainServiceImpl<HumanResourcePayrollPayRate, CreatePayRate,CreatePayRate> implements
        HumanResourcePayrollPayRateService {

    private final HumanResourcePayrollPayRateRepository humanResourcePayrollPayRateRepository;
    private final HumanResourcePayrollPayPeriodRepository humanResourcePayrollPayPeriodRepository;

    public HumanResourcePayrollPayRateServiceImpl(HumanResourcePayrollPayRateRepository humanResourcePayrollPayRateRepository, HumanResourcePayrollPayPeriodRepository humanResourcePayrollPayPeriodRepository) {
        super(humanResourcePayrollPayRateRepository);
        this.humanResourcePayrollPayRateRepository = humanResourcePayrollPayRateRepository;
        this.humanResourcePayrollPayPeriodRepository = humanResourcePayrollPayPeriodRepository;
    }

    @Override
    protected Class<HumanResourcePayrollPayRate> getEntityClass() {
        return null;
    }

    @Override
    public HumanResourcePayrollPayRate create(CreatePayRate createPayRate) {
        try{
            val payRate = HumanResourcePayrollPayRate.fromCommand(createPayRate);
            val period = humanResourcePayrollPayPeriodRepository.findById(createPayRate.getPayPeriodId())
                    .orElseThrow(()-> new IllegalArgumentException("PayPeriod not found"));
            payRate.setPayPeriod(period);
            return humanResourcePayrollPayRateRepository.save(payRate);
        } catch (RuntimeException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public HumanResourcePayrollPayRate update(CreatePayRate createPayRate) {
        return null;
    }
}
