package com.edupack.Hr.context.services;

import com.edupack.commons.service.DomainService;
import com.edupack.Hr.context.Models.HumanResourceDepartment;
import com.edupack.Hr.context.services.commands.CreateDepartment;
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
