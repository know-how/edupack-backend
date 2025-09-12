package com.edupack.internalaudit.services.serviceImpl;

import com.edupack.commons.exceptions.InvalidRequestException;
import com.edupack.commons.service.DomainServiceImpl;
import com.edupack.internalaudit.Models.InternalAudit;
import com.edupack.internalaudit.Repositories.InternalAuditRepository;
import com.edupack.internalaudit.services.InternalAuditService;
import com.edupack.internalaudit.services.commands.CreateInternalAudit;
import lombok.extern.slf4j.Slf4j;
import lombok.val;
import org.springframework.stereotype.Service;

/**
 * @author knowhow
 * @Project edupack-backend
 * @Package com.edupack.internalaudit.services.serviceImpl
 * @Date 29/09/2023
 */
@Service
@Slf4j
public class InternalAuditServiceImpl extends DomainServiceImpl<InternalAudit, CreateInternalAudit,CreateInternalAudit> implements
        InternalAuditService {

    private  final InternalAuditRepository internalAuditRepository;

    public InternalAuditServiceImpl(InternalAuditRepository internalAuditRepository) {
        super(internalAuditRepository);
        this.internalAuditRepository = internalAuditRepository;
    }

    @Override
    public InternalAudit create(CreateInternalAudit createInternalAudit) {
        try{
            val internal = InternalAudit.fromCommand(createInternalAudit);
            return internalAuditRepository.save(internal);
        }catch (Exception ex){
            throw new InvalidRequestException("Error creating audit trait");
        }
    }

    @Override
    public InternalAudit update(CreateInternalAudit createInternalAudit) {
        return null;
    }

    @Override
    protected Class<InternalAudit> getEntityClass() {
        return InternalAudit.class;
    }
}
