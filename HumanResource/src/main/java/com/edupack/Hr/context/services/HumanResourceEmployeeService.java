package com.edupack.Hr.context.services;

import com.edupack.commons.service.DomainService;
import com.edupack.Hr.context.Models.HumanResourceEmployee;
import com.edupack.Hr.context.services.commands.CreateEmployeeCommand;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.Map;

/**
 * @author knowhow
 * @Project IntelliJ IDEA
 * @Package com.edupack.hr.context.com.edupack.projects.services
 * @Date 14/11/2022
 */
@Service
public interface HumanResourceEmployeeService extends DomainService<HumanResourceEmployee, CreateEmployeeCommand, CreateEmployeeCommand> {
    HumanResourceEmployee changeEmployeeStatus(long employeeId, boolean status);

    HumanResourceEmployee updateMyAccount(CreateEmployeeCommand updateEmployeeCommand);

    HumanResourceEmployee findEmployee(long employeeId, String phone_number, String email);

    Page<HumanResourceEmployee> findAllDeep(Pageable pageable, String searchQuery, Map<String, String> filters);
}
