package com.edupack.Leave.context.services.serviceImpl;

import com.edupack.Leave.context.Models.HumanResourceLeaveAttachmentType;
import com.edupack.Leave.context.Models.HumanResourceLeaveType;
import com.edupack.Leave.context.Repositories.HumanResourceLeaveAttachmentTypeRepository;
import com.edupack.Leave.context.Repositories.HumanResourceLeaveTypeRepository;
import com.edupack.Leave.context.services.HumanResourceLeaveTypeService;
import com.edupack.Leave.context.services.commands.CreateLeaveType;
import com.edupack.commons.exceptions.InvalidRequestException;
import com.edupack.commons.service.DomainServiceImpl;
import lombok.extern.slf4j.Slf4j;
import lombok.val;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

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

    private final HumanResourceLeaveTypeRepository humanResourceLeaveTypeRepository;
    private final HumanResourceLeaveAttachmentTypeRepository humanResourceLeaveAttachmentTypeRepository;

    public HumanResourceLeaveTypeServiceImpl(HumanResourceLeaveTypeRepository humanResourceLeaveTypeRepository, HumanResourceLeaveAttachmentTypeRepository humanResourceLeaveAttachmentTypeRepository) {
        super(humanResourceLeaveTypeRepository);
        this.humanResourceLeaveTypeRepository = humanResourceLeaveTypeRepository;
        this.humanResourceLeaveAttachmentTypeRepository = humanResourceLeaveAttachmentTypeRepository;
    }

    @Override
    public HumanResourceLeaveType create(CreateLeaveType createLeaveType) {
        try{
            if(humanResourceLeaveTypeRepository.existsByName(createLeaveType.getName())){
                throw new InvalidRequestException("Leave type already exists");
            }

            List<HumanResourceLeaveAttachmentType> allAttachment = new ArrayList<>();
            val leaveType = HumanResourceLeaveType.fromCommand(createLeaveType);
            for (Long attachment : createLeaveType.getDocumentationRequirements()){
                val attachmentItem = humanResourceLeaveAttachmentTypeRepository.findById(attachment)
                        .orElseThrow(() -> new InvalidRequestException("Attachment not found"));
                allAttachment.add(attachmentItem);
            }
            leaveType.setDocumentationRequirements(allAttachment);
            return humanResourceLeaveTypeRepository.save(leaveType);
        } catch (RuntimeException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public HumanResourceLeaveType update(CreateLeaveType createLeaveType) {
        try{
            if(humanResourceLeaveTypeRepository.existsByNameAndIdIsNot(createLeaveType.getName(), createLeaveType.getId())){
                throw new InvalidRequestException("Leave type already exists");
            }
            val leaveType = findById(createLeaveType.getId());
            return humanResourceLeaveTypeRepository.save(leaveType);
        } catch (RuntimeException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    protected Class<HumanResourceLeaveType> getEntityClass() {
        return null;
    }
}
