package com.edupack.Leave.context.services.serviceImpl;

import com.edupack.Leave.context.Models.HumanResourceLeaveCarryOver;
import com.edupack.Leave.context.Repositories.HumanResourceLeaveCarryOverRepository;
import com.edupack.Leave.context.services.HumanResourceLeaveCarryOverService;
import com.edupack.Leave.context.services.commands.CreateLeaveCarryOver;
import com.edupack.commons.service.DomainServiceImpl;

/**
 * @author knowhow
 * @Project edupack-backend
 * @Package com.edupack.Leave.context.services.serviceImpl
 * @Date 20/09/2023
 */
public class HumanResourceLeaveCarryOverServiceImpl extends DomainServiceImpl<HumanResourceLeaveCarryOver, CreateLeaveCarryOver,CreateLeaveCarryOver> implements
        HumanResourceLeaveCarryOverService {

    private final HumanResourceLeaveCarryOverRepository humanResourceLeaveCarryOverRepository;

    public HumanResourceLeaveCarryOverServiceImpl(HumanResourceLeaveCarryOverRepository humanResourceLeaveCarryOverRepository) {
        super(humanResourceLeaveCarryOverRepository);
        this.humanResourceLeaveCarryOverRepository = humanResourceLeaveCarryOverRepository;
    }

    @Override
    public HumanResourceLeaveCarryOver create(CreateLeaveCarryOver createLeaveCarryOver) {
        return null;
    }

    @Override
    public HumanResourceLeaveCarryOver update(CreateLeaveCarryOver createLeaveCarryOver) {
        return null;
    }

    @Override
    protected Class<HumanResourceLeaveCarryOver> getEntityClass() {
        return null;
    }
}
