package com.edupack.Hr.context.services;

import com.edupack.commons.service.DomainService;
import com.edupack.Hr.context.Models.HumanResourceSubDepartment;
import com.edupack.Hr.context.services.commands.SubDepartmentCommand;
import org.springframework.stereotype.Service;

/**
 * @author knowhow
 * @Project IntelliJ IDEA
 * @Package com.edupack.hr.context.com.edupack.projects.services
 * @Date 14/11/2022
 */
@Service
public interface HumanResourceSubDepartmentService extends DomainService<HumanResourceSubDepartment, SubDepartmentCommand, SubDepartmentCommand> {}
