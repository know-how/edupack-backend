package com.edupack.Leave.context.services.serviceImpl;

import com.edupack.Hr.context.Repositories.HumanResourceEmployeeRepository;
import com.edupack.Leave.context.Models.HumanResourceLeaveLedger;
import com.edupack.Leave.context.Repositories.HumanResourceLeaveLedgerRepository;
import com.edupack.Leave.context.Repositories.HumanResourceLeaveTypeRepository;
import com.edupack.Leave.context.services.HumanResourceLeaveLedgerService;
import com.edupack.Leave.context.services.commands.CreateLeaveLedger;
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
public class HumanResourceLeaveLedgerServiceImpl extends DomainServiceImpl<HumanResourceLeaveLedger, CreateLeaveLedger, CreateLeaveLedger> implements
        HumanResourceLeaveLedgerService {

    private final HumanResourceLeaveLedgerRepository humanResourceLeaveLedgerRepository;
    private final HumanResourceEmployeeRepository employeeRepository;
    private final HumanResourceLeaveTypeRepository humanResourceLeaveTypeRepository;

    public HumanResourceLeaveLedgerServiceImpl(HumanResourceLeaveLedgerRepository humanResourceLeaveLedgerRepository,
                                               HumanResourceEmployeeRepository employeeRepository,
                                               HumanResourceLeaveTypeRepository humanResourceLeaveTypeRepository) {
        super(humanResourceLeaveLedgerRepository);
        this.humanResourceLeaveLedgerRepository = humanResourceLeaveLedgerRepository;
        this.employeeRepository = employeeRepository;
        this.humanResourceLeaveTypeRepository = humanResourceLeaveTypeRepository;
    }

    @Override
    public HumanResourceLeaveLedger create(CreateLeaveLedger createLeaveLedger) {
        try {
            val employee = employeeRepository.findById(createLeaveLedger.getEmployee())
                    .orElseThrow(() -> new InvalidRequestException("Employee not found"));
            val leaveType = humanResourceLeaveTypeRepository.findById(createLeaveLedger.getLeaveType())
                    .orElseThrow(() -> new InvalidRequestException("Leave type not found"));
            val ledger = HumanResourceLeaveLedger.fromCommand(createLeaveLedger);
            ledger.setEmployee(employee);
            ledger.setLeaveType(leaveType);
            return humanResourceLeaveLedgerRepository.save(ledger);
        } catch (RuntimeException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public HumanResourceLeaveLedger update(CreateLeaveLedger createLeaveLedger) {
        try {
            val employee = employeeRepository.findById(createLeaveLedger.getEmployee())
                    .orElseThrow(() -> new InvalidRequestException("Employee not found"));
            val leaveType = humanResourceLeaveTypeRepository.findById(createLeaveLedger.getLeaveType())
                    .orElseThrow(() -> new InvalidRequestException("Leave type not found"));
            val ledger = findById(createLeaveLedger.getId());
            ledger.setEmployee(employee);
            ledger.setLeaveType(leaveType);
            ledger.update(createLeaveLedger);
            return humanResourceLeaveLedgerRepository.save(ledger);
        } catch (RuntimeException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    protected Class<HumanResourceLeaveLedger> getEntityClass() {
        return HumanResourceLeaveLedger.class;
    }
}
