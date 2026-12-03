package com.edupack.Leave.context.services.serviceImpl;

import com.edupack.Hr.context.Repositories.HumanResourceEmployeeRepository;
import com.edupack.Leave.context.Models.HumanResourceLeaveBalance;
import com.edupack.Leave.context.Repositories.HumanResourceLeaveBalanceRepository;
import com.edupack.Leave.context.Repositories.HumanResourceLeaveTypeRepository;
import com.edupack.Leave.context.services.HumanResourceLeaveBalanceService;
import com.edupack.Leave.context.services.commands.CreateLeaveBalance;
import com.edupack.commons.exceptions.InvalidRequestException;
import com.edupack.commons.service.DomainServiceImpl;
import lombok.val;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

/**
 * @author knowhow
 * @Project edupack-backend
 * @Package com.edupack.Leave.context.services.serviceImpl
 * @Date 20/09/2023
 */
@Service
@Slf4j
public class HumanResourceLeaveBalanceServiceImpl extends DomainServiceImpl<HumanResourceLeaveBalance, CreateLeaveBalance,CreateLeaveBalance> implements
        HumanResourceLeaveBalanceService {

    private final HumanResourceLeaveBalanceRepository humanResourceLeaveBalanceRepository;
    private final HumanResourceEmployeeRepository employeeRepository;
    private final HumanResourceLeaveTypeRepository humanResourceLeaveTypeRepository;

    public HumanResourceLeaveBalanceServiceImpl(HumanResourceLeaveBalanceRepository humanResourceLeaveBalanceRepository, HumanResourceEmployeeRepository employeeRepository, HumanResourceLeaveTypeRepository humanResourceLeaveTypeRepository) {
        super(humanResourceLeaveBalanceRepository);
        this.humanResourceLeaveBalanceRepository = humanResourceLeaveBalanceRepository;
        this.employeeRepository = employeeRepository;
        this.humanResourceLeaveTypeRepository = humanResourceLeaveTypeRepository;
    }

    @Override
    public HumanResourceLeaveBalance create(CreateLeaveBalance createLeaveBalance) {
        try{
            val employee = employeeRepository.findById(createLeaveBalance.getEmployee())
                    .orElseThrow(() -> new InvalidRequestException("Employee not found"));
            val leaveType = humanResourceLeaveTypeRepository.findById(createLeaveBalance.getLeaveType())
                    .orElseThrow(() -> new InvalidRequestException("Leave type not found"));
            val leaveBalance = HumanResourceLeaveBalance.fromCommand(createLeaveBalance);
            leaveBalance.setEmployee(employee);
            leaveBalance.setLeaveType(leaveType);
            return humanResourceLeaveBalanceRepository.save(leaveBalance);
        } catch (RuntimeException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public HumanResourceLeaveBalance update(CreateLeaveBalance createLeaveBalance) {
        try{
            val employee = employeeRepository.findById(createLeaveBalance.getEmployee())
                    .orElseThrow(() -> new InvalidRequestException("Employee not found"));
            val leaveType = humanResourceLeaveTypeRepository.findById(createLeaveBalance.getLeaveType())
                    .orElseThrow(() -> new InvalidRequestException("Leave type not found"));
            val leaveBalance = findById(createLeaveBalance.getId());
            leaveBalance.setEmployee(employee);
            leaveBalance.setLeaveType(leaveType);
            leaveBalance.update(createLeaveBalance);
            return humanResourceLeaveBalanceRepository.save(leaveBalance);
        } catch (RuntimeException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    protected Class<HumanResourceLeaveBalance> getEntityClass() {
        return HumanResourceLeaveBalance.class;
    }
}
