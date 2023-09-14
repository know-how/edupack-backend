package com.edupack.Hr.context.services;

import com.edupack.commons.service.DomainService;
import com.edupack.Hr.context.models.HumanResourceEmployee;
import com.edupack.Hr.context.models.HumanResourceEmployeeDocument;
import com.edupack.Hr.context.services.commands.CreateDocument;
import org.springframework.stereotype.Service;

import java.util.Collection;

/**
 * @author knowhow
 * @Project IntelliJ IDEA
 * @Package com.edupack.hr.context.com.edupack.projects.services
 * @Date 15/11/2022
 */
@Service
public interface HumanResourceEmployeeDocumentService extends DomainService<HumanResourceEmployeeDocument, CreateDocument, CreateDocument> {
    Collection<HumanResourceEmployeeDocument> findByEmployee(HumanResourceEmployee employee);
}
