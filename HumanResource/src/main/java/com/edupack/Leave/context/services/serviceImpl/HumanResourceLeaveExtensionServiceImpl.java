package com.edupack.Leave.context.services.serviceImpl;

import com.edupack.Leave.context.Models.HumanResourceLeaveExtension;
import com.edupack.Leave.context.Models.HumanResourceLeaveType;
import com.edupack.Leave.context.Repositories.HumanResourceLeaveApplicationRepository;
import com.edupack.Leave.context.Repositories.HumanResourceLeaveExtensionRepository;
import com.edupack.Leave.context.services.HumanResourceLeaveExtensionService;
import com.edupack.Leave.context.services.commands.CreateLeaveExtension;
import com.edupack.commons.exceptions.InvalidRequestException;
import com.edupack.commons.service.DomainServiceImpl;
import lombok.extern.slf4j.Slf4j;
import lombok.val;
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
    private final HumanResourceLeaveApplicationRepository humanResourceLeaveApplicationRepository;

    public HumanResourceLeaveExtensionServiceImpl(HumanResourceLeaveExtensionRepository humanResourceLeaveExtensionRepository, HumanResourceLeaveApplicationRepository humanResourceLeaveApplicationRepository) {
        super(humanResourceLeaveExtensionRepository);
        this.humanResourceLeaveExtensionRepository = humanResourceLeaveExtensionRepository;
        this.humanResourceLeaveApplicationRepository = humanResourceLeaveApplicationRepository;
    }

    @Override
    public HumanResourceLeaveExtension create(CreateLeaveExtension createLeaveExtension) {
        try{
            val leaveExtension = HumanResourceLeaveExtension.fromCommand(createLeaveExtension);
            val originalApplication = humanResourceLeaveApplicationRepository.findById(createLeaveExtension.getOriginalLeaveId())
                    .orElseThrow(() -> new InvalidRequestException("Original leave application not found"));
            leaveExtension.setOriginalLeave(originalApplication);
            return humanResourceLeaveExtensionRepository.save(leaveExtension);
        } catch (RuntimeException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public HumanResourceLeaveExtension update(CreateLeaveExtension createLeaveExtension) {
        try{
            val leaveExtension = findById(createLeaveExtension.getId());
            val originalApplication = humanResourceLeaveApplicationRepository.findById(createLeaveExtension.getOriginalLeaveId())
                    .orElseThrow(() -> new InvalidRequestException("Original leave application not found"));
            leaveExtension.setOriginalLeave(originalApplication);
            return humanResourceLeaveExtensionRepository.save(leaveExtension);
        } catch (RuntimeException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    protected Class<HumanResourceLeaveExtension> getEntityClass() {
        return null;
    }
}
