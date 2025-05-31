package com.edupack.Leave.context.services.serviceImpl;

import com.edupack.Leave.context.Models.HumanResourceLeaveAttachmentType;
import com.edupack.Leave.context.Repositories.HumanResourceLeaveAttachmentTypeRepository;
import com.edupack.Leave.context.services.HumanResourceLeaveAttachmentTypeService;
import com.edupack.Leave.context.services.commands.CreateLeaveAttachmentType;
import com.edupack.commons.service.DomainServiceImpl;
import lombok.val;
import org.springframework.stereotype.Service;

/**
 * @Author : Knowleldge Kwaramba
 * @Project : edupack-backend
 * @Package : com.edupack.Leave.context.services.serviceImpl
 * @DATE : 05/22/2025
 */
@Service
public class HumanResourceLeaveAttachmentTypeServiceImpl extends DomainServiceImpl<HumanResourceLeaveAttachmentType, CreateLeaveAttachmentType, CreateLeaveAttachmentType> implements
        HumanResourceLeaveAttachmentTypeService {
    private final HumanResourceLeaveAttachmentTypeRepository humanResourceLeaveAttachmentTypeRepository;

    public HumanResourceLeaveAttachmentTypeServiceImpl(HumanResourceLeaveAttachmentTypeRepository humanResourceLeaveAttachmentTypeRepository) {
        super(humanResourceLeaveAttachmentTypeRepository);
        this.humanResourceLeaveAttachmentTypeRepository = humanResourceLeaveAttachmentTypeRepository;
    }

    @Override
    protected Class<HumanResourceLeaveAttachmentType> getEntityClass() {
        return null;
    }

    @Override
    public HumanResourceLeaveAttachmentType create(CreateLeaveAttachmentType createLeaveAttachmentType) {
        try{
            if (humanResourceLeaveAttachmentTypeRepository.existsByDocumentName(createLeaveAttachmentType.getDocumentName())) {
                throw new Exception("Attachment name already exists");
            }

            val document = HumanResourceLeaveAttachmentType.fromCommand(createLeaveAttachmentType);
            return humanResourceLeaveAttachmentTypeRepository.save(document);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public HumanResourceLeaveAttachmentType update(CreateLeaveAttachmentType createLeaveAttachmentType) {
        try{
            if (humanResourceLeaveAttachmentTypeRepository.existsByDocumentNameAndIdIsNot(createLeaveAttachmentType.getDocumentName(), createLeaveAttachmentType.getId())) {
                throw new Exception("Attachment name already exists with name: " + createLeaveAttachmentType.getDocumentName());
            }
            val document = findById(createLeaveAttachmentType.getId());
            document.update(createLeaveAttachmentType);
            return humanResourceLeaveAttachmentTypeRepository.save(document);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }
}
