package com.edupack.Leave.context.services.serviceImpl;

import com.edupack.Leave.context.Models.HumanResourceLeaveExtension;
import com.edupack.Leave.context.Repositories.HumanResourceLeaveExtensionRepository;
import com.edupack.Leave.context.services.HumanResourceLeaveExtensionService;
import com.edupack.Leave.context.services.commands.CreateLeaveExtension;
import com.edupack.commons.service.DomainServiceImpl;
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
public class HumanResourceLeaveExtensionServiceImpl extends DomainServiceImpl<HumanResourceLeaveExtension, CreateLeaveExtension,CreateLeaveExtension> implements
        HumanResourceLeaveExtensionService {

    private final HumanResourceLeaveExtensionRepository humanResourceLeaveExtensionRepository;

    public HumanResourceLeaveExtensionServiceImpl(HumanResourceLeaveExtensionRepository humanResourceLeaveExtensionRepository) {
        super(humanResourceLeaveExtensionRepository);
        this.humanResourceLeaveExtensionRepository = humanResourceLeaveExtensionRepository;
    }

    @Override
    public HumanResourceLeaveExtension create(CreateLeaveExtension createLeaveExtension) {
        return null;
    }

    @Override
    public HumanResourceLeaveExtension update(CreateLeaveExtension createLeaveExtension) {
        return null;
    }

    @Override
    protected Class<HumanResourceLeaveExtension> getEntityClass() {
        return null;
    }
}
