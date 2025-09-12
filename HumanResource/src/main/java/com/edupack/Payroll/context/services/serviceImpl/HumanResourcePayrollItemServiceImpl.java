package com.edupack.Payroll.context.services.serviceImpl;

import com.edupack.Hr.context.Models.HumanResourceEmployee;
import com.edupack.Hr.context.Repositories.HumanResourceEmployeeRepository;
import com.edupack.Payroll.context.Models.HumanResourcePayroll;
import com.edupack.Payroll.context.Models.HumanResourcePayrollItem;
import com.edupack.Payroll.context.Models.HumanResourcePayrollPayComponent;
import com.edupack.Payroll.context.Repositories.HumanResourcePayrollItemRepository;
import com.edupack.Payroll.context.Repositories.HumanResourcePayrollPayComponentRepository;
import com.edupack.Payroll.context.Repositories.HumanResourcePayrollRepository;
import com.edupack.Payroll.context.services.HumanResourcePayrollItemService;
import com.edupack.Payroll.context.services.commands.CreateContribution;
import com.edupack.Payroll.context.services.commands.CreatePayrollItem;
import com.edupack.commons.jpa.BaseDao;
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
public class HumanResourcePayrollItemServiceImpl extends DomainServiceImpl<HumanResourcePayrollItem, CreatePayrollItem,CreatePayrollItem> implements
        HumanResourcePayrollItemService {

    private final HumanResourcePayrollItemRepository humanResourcePayrollItemRepository;
    private final HumanResourcePayrollRepository humanResourcePayrollRepository;
    private final HumanResourceEmployeeRepository humanResourceEmployeeRepository;
    private final HumanResourcePayrollPayComponentRepository humanResourcePayrollPayComponentRepository;

    public HumanResourcePayrollItemServiceImpl(HumanResourcePayrollItemRepository humanResourcePayrollItemRepository,
                                               HumanResourcePayrollRepository humanResourcePayrollRepository,
                                               HumanResourceEmployeeRepository humanResourceEmployeeRepository,
                                               HumanResourcePayrollPayComponentRepository humanResourcePayrollPayComponentRepository) {
        super(humanResourcePayrollItemRepository);
        this.humanResourcePayrollItemRepository = humanResourcePayrollItemRepository;
        this.humanResourcePayrollRepository = humanResourcePayrollRepository;
        this.humanResourceEmployeeRepository = humanResourceEmployeeRepository;
        this.humanResourcePayrollPayComponentRepository = humanResourcePayrollPayComponentRepository;
    }

    @Override
    protected Class<HumanResourcePayrollItem> getEntityClass() {
        return null;
    }

    @Override
    public HumanResourcePayrollItem create(CreatePayrollItem createPayrollItem) {
        try{
            val item = HumanResourcePayrollItem.fromCommand(createPayrollItem);
//            val payroll = humanResourcePayrollRepository.findById(createPayrollItem.getPayrollId())
//                    .orElseThrow(() -> new IllegalArgumentException("Payroll not found"));
            val payComponent = humanResourcePayrollPayComponentRepository.findById(createPayrollItem.getPayComponentId())
                    .orElseThrow(() -> new IllegalArgumentException("PayComponent not found"));
//            item.setPayroll(payroll);
            item.setPayComponent(payComponent);
            return humanResourcePayrollItemRepository.save(item);
        } catch (RuntimeException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public HumanResourcePayrollItem update(CreatePayrollItem createPayrollItem) {
        try{
            val item = findById(createPayrollItem.getId());
//            val payroll = humanResourcePayrollRepository.findById(createPayrollItem.getPayrollId())
//                    .orElseThrow(() -> new IllegalArgumentException("Payroll not found"));
            val payComponent = humanResourcePayrollPayComponentRepository.findById(createPayrollItem.getPayComponentId())
                    .orElseThrow(() -> new IllegalArgumentException("PayComponent not found"));
//            item.setPayroll(payroll);
            item.setPayComponent(payComponent);
            return humanResourcePayrollItemRepository.save(item);
        } catch (RuntimeException e) {
            throw new RuntimeException(e);
        }
    }
}
