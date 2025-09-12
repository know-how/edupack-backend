package com.edupack.Payroll.context.services.serviceImpl;

import com.edupack.Payroll.context.Models.HumanResourcePayroll;
import com.edupack.Payroll.context.Repositories.HumanResourcePayrollPayPeriodRepository;
import com.edupack.Payroll.context.Repositories.HumanResourcePayrollRepository;
import com.edupack.Payroll.context.services.HumanResourcePayrollService;
import com.edupack.Payroll.context.services.commands.CreatePayroll;
import com.edupack.commons.exceptions.InvalidRequestException;
import com.edupack.commons.service.DomainServiceImpl;
import com.edupack.enums.PayrollStatus;
import lombok.val;
import org.springframework.stereotype.Service;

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
    private final HumanResourcePayrollPayPeriodRepository humanResourcePayrollPayPeriodRepository;

    public HumanResourcePayrollServiceImpl(HumanResourcePayrollRepository humanResourcePayrollRepository, HumanResourcePayrollPayPeriodRepository humanResourcePayrollPayPeriodRepository) {
        super(humanResourcePayrollRepository);
        this.humanResourcePayrollRepository = humanResourcePayrollRepository;
        this.humanResourcePayrollPayPeriodRepository = humanResourcePayrollPayPeriodRepository;
    }

    @Override
    protected Class<HumanResourcePayroll> getEntityClass() {
        return null;
    }

    @Override
    public HumanResourcePayroll create(CreatePayroll createPayroll) {
        try {
            createPayroll.setStatus(PayrollStatus.PENDING);
            val payroll = HumanResourcePayroll.fromCommand(createPayroll);
            val payrollPeriod = humanResourcePayrollPayPeriodRepository.findById(createPayroll.getPayPeriod())
                    .orElseThrow(() -> new InvalidRequestException("Payroll period not found"));
            payroll.setPayPeriod(payrollPeriod);
            return humanResourcePayrollRepository.save(payroll);
        } catch (RuntimeException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public HumanResourcePayroll update(CreatePayroll createPayroll) {
        try {
            val payroll = findById(createPayroll.getId());
            val payrollPeriod = humanResourcePayrollPayPeriodRepository.findById(createPayroll.getPayPeriod())
                    .orElseThrow(() -> new InvalidRequestException("Payroll period not found"));
            payroll.setPayPeriod(payrollPeriod);
            payroll.update(createPayroll);
            return humanResourcePayrollRepository.save(payroll);
        } catch (RuntimeException e) {
            throw new RuntimeException(e);
        }
    }
}
