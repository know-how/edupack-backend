package com.edupack.Hr.context.services;

import com.edupack.Hr.context.Models.HumanResourceEmployee;
import com.edupack.Hr.context.Models.HumanResourceEmployeeBaseSalary;
import com.edupack.Hr.context.services.commands.CreateBaseSalary;
import com.edupack.commons.service.DomainService;
import org.springframework.stereotype.Service;

import java.util.Optional;

/**
 * @author knowhow
 * @Project edupack-backend
 * @Package com.edupack.Hr.context.services
 * @Date 25/09/2023
 */
@Service
public interface HumanResourceEmployeeBaseSalaryService extends DomainService<HumanResourceEmployeeBaseSalary, CreateBaseSalary,CreateBaseSalary> {
}
