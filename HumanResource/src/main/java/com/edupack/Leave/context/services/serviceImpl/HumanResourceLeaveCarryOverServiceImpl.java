package com.edupack.Leave.context.services.serviceImpl;

import com.edupack.Hr.context.Repositories.HumanResourceEmployeeRepository;
import com.edupack.Leave.context.Models.HumanResourceLeaveCarryOver;
import com.edupack.Leave.context.Repositories.HumanResourceLeaveCarryOverRepository;
import com.edupack.Leave.context.Repositories.HumanResourceLeaveTypeRepository;
import com.edupack.Leave.context.services.HumanResourceLeaveCarryOverService;
import com.edupack.Leave.context.services.commands.CreateLeaveCarryOver;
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
public class HumanResourceLeaveCarryOverServiceImpl extends DomainServiceImpl<HumanResourceLeaveCarryOver, CreateLeaveCarryOver,CreateLeaveCarryOver> implements
        HumanResourceLeaveCarryOverService {

    private final HumanResourceLeaveCarryOverRepository humanResourceLeaveCarryOverRepository;
    private final HumanResourceEmployeeRepository employeeRepository;
    private final HumanResourceLeaveTypeRepository humanResourceLeaveTypeRepository;

    public HumanResourceLeaveCarryOverServiceImpl(HumanResourceLeaveCarryOverRepository humanResourceLeaveCarryOverRepository, HumanResourceEmployeeRepository employeeRepository, HumanResourceLeaveTypeRepository humanResourceLeaveTypeRepository) {
        super(humanResourceLeaveCarryOverRepository);
        this.humanResourceLeaveCarryOverRepository = humanResourceLeaveCarryOverRepository;
        this.employeeRepository = employeeRepository;
        this.humanResourceLeaveTypeRepository = humanResourceLeaveTypeRepository;
    }

    @Override
    public HumanResourceLeaveCarryOver create(CreateLeaveCarryOver createLeaveCarryOver) {
        try {
            val employee = employeeRepository.findById(createLeaveCarryOver.getEmployee())
                    .orElseThrow(() -> new InvalidRequestException("Employee not found"));
            val leaveType = humanResourceLeaveTypeRepository.findById(createLeaveCarryOver.getLeaveType())
                    .orElseThrow(() -> new InvalidRequestException("Leave type not found"));
            val carryOver = HumanResourceLeaveCarryOver.fromCommand(createLeaveCarryOver);
            carryOver.setEmployee(employee);
            carryOver.setLeaveType(leaveType);
            return humanResourceLeaveCarryOverRepository.save(carryOver);
        } catch (RuntimeException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public HumanResourceLeaveCarryOver update(CreateLeaveCarryOver createLeaveCarryOver) {
        try {
            val employee = employeeRepository.findById(createLeaveCarryOver.getEmployee())
                    .orElseThrow(() -> new InvalidRequestException("Employee not found"));
            val leaveType = humanResourceLeaveTypeRepository.findById(createLeaveCarryOver.getLeaveType())
                    .orElseThrow(() -> new InvalidRequestException("Leave type not found"));
            val carryOver = findById(createLeaveCarryOver.getId());
            carryOver.setEmployee(employee);
            carryOver.setLeaveType(leaveType);
            carryOver.update(createLeaveCarryOver);
            return humanResourceLeaveCarryOverRepository.save(carryOver);
        } catch (RuntimeException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    protected Class<HumanResourceLeaveCarryOver> getEntityClass() {
        return HumanResourceLeaveCarryOver.class;
    }
}
