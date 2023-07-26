package com.edupack.hr.context.services;

import com.edupack.commons.service.DomainService;
import com.edupack.hr.context.models.HumanResourceEmployee;
import com.edupack.hr.context.services.Create.CreateEmployeeCommand;
import com.edupack.hr.context.services.Update.UpdateEmployeeCommand;
import org.springframework.stereotype.Service;

/**
 * @author knowhow
 * @Project IntelliJ IDEA
 * @Package com.edupack.hr.context.com.edupack.projects.services
 * @Date 14/11/2022
 */
@Service
public interface HumanResourceEmployeeService extends DomainService<HumanResourceEmployee, CreateEmployeeCommand, UpdateEmployeeCommand> {
    HumanResourceEmployee changeEmployeeStatus(long employeeId, boolean status);

    HumanResourceEmployee updateMyAccount(UpdateEmployeeCommand updateEmployeeCommand);

    HumanResourceEmployee findEmployee(long employeeId, String phone_number, String email);
}
