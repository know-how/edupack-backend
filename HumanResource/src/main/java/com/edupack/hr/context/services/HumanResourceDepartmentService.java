package com.edupack.hr.context.services;

import com.edupack.commons.service.DomainService;
import com.edupack.hr.context.models.HumanResourceDepartment;
import com.edupack.hr.context.services.Create.CreateDepartment;
import org.springframework.stereotype.Service;

/**
 * @author knowhow
 * @Project IntelliJ IDEA
 * @Package com.edupack.hr.context.com.edupack.projects.services
 * @Date 14/11/2022
 */
@Service
public interface HumanResourceDepartmentService extends DomainService<HumanResourceDepartment, CreateDepartment, CreateDepartment> {
}
