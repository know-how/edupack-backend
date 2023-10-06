package com.edupack.internalaudit.services;

import com.edupack.commons.service.DomainService;
import com.edupack.internalaudit.Models.InternalAudit;
import com.edupack.internalaudit.services.commands.CreateInternalAudit;

/**
 * @author knowhow
 * @Project edupack-backend
 * @Package com.edupack.internalaudit.services
 * @Date 29/09/2023
 */
public interface InternalAuditService extends DomainService<InternalAudit, CreateInternalAudit,CreateInternalAudit> {
}
