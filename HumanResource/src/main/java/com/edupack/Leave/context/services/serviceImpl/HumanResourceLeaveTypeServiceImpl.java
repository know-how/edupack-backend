package com.edupack.Leave.context.services.serviceImpl;

import com.edupack.Leave.context.Models.HumanResourceLeaveType;
import com.edupack.Leave.context.Repositories.HumanResourceLeaveTypeRepsoitory;
import com.edupack.Leave.context.services.HumanResourceLeaveTypeService;
import com.edupack.Leave.context.services.commands.CreateLeaveType;
import com.edupack.commons.exceptions.InvalidRequestException;
import com.edupack.commons.service.DomainServiceImpl;
import lombok.extern.slf4j.Slf4j;
import lombok.val;
import org.springframework.stereotype.Service;

/**
 * @author knowhow
 * @Project edupack-backend
 * @Package com.edupack.Leave.context.services.serviceImpl
 * @Date 19/09/2023
 */
@Service
@Slf4j
public class HumanResourceLeaveTypeServiceImpl extends DomainServiceImpl<HumanResourceLeaveType, CreateLeaveType, CreateLeaveType> implements
        HumanResourceLeaveTypeService {

    private final HumanResourceLeaveTypeRepsoitory humanResourceLeaveTypeRepsoitory;

    public HumanResourceLeaveTypeServiceImpl(HumanResourceLeaveTypeRepsoitory humanResourceLeaveTypeRepsoitory) {
        super(humanResourceLeaveTypeRepsoitory);
        this.humanResourceLeaveTypeRepsoitory = humanResourceLeaveTypeRepsoitory;
    }

    @Override
    public HumanResourceLeaveType create(CreateLeaveType createLeaveType) {
        try{
            if(humanResourceLeaveTypeRepsoitory.existsByName(createLeaveType.getName())){
                throw new InvalidRequestException("Leave type already exists");
            }
            val leaveType = HumanResourceLeaveType.fromCommand(createLeaveType);
            return humanResourceLeaveTypeRepsoitory.save(leaveType);
        } catch (RuntimeException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public HumanResourceLeaveType update(CreateLeaveType createLeaveType) {
        try{
            if(humanResourceLeaveTypeRepsoitory.existsByNameAndIdIsNot(createLeaveType.getName(), createLeaveType.getId())){
                throw new InvalidRequestException("Leave type already exists");
            }
            val leaveType = findById(createLeaveType.getId());
            return humanResourceLeaveTypeRepsoitory.save(leaveType);
        } catch (RuntimeException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    protected Class<HumanResourceLeaveType> getEntityClass() {
        return null;
    }
}
