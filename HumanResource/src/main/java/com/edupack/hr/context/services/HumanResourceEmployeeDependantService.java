package com.edupack.hr.context.services;

import com.edupack.commons.service.DomainService;
import com.edupack.hr.context.models.HumanResourceEmployee;
import com.edupack.hr.context.models.HumanResourceEmployeeDependant;
import com.edupack.hr.context.services.Create.CreateEmployeeBankDetailes;
import com.edupack.hr.context.services.Create.CreateEmployeeDependant;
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
