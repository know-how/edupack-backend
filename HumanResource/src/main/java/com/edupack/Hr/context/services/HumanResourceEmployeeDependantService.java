package com.edupack.Hr.context.services;

import com.edupack.commons.service.DomainService;
import com.edupack.Hr.context.Models.HumanResourceEmployee;
import com.edupack.Hr.context.Models.HumanResourceEmployeeDependant;
import com.edupack.Hr.context.services.commands.CreateEmployeeDependant;
import org.springframework.stereotype.Service;

import java.util.Collection;

/**
 * @author knowhow
 * @Project IntelliJ IDEA
 * @Package com.edupack.hr.context.com.edupack.projects.services
 * @Date 15/11/2022
 */
@Service
public interface HumanResourceEmployeeDependantService extends DomainService<HumanResourceEmployeeDependant, CreateEmployeeDependant, CreateEmployeeDependant> {
    Collection<HumanResourceEmployeeDependant> findEmployeeDependencies(HumanResourceEmployee employee);
}
