package com.edupack.hr.context.services;

import com.edupack.commons.service.DomainService;
import com.edupack.hr.context.models.HumanResourceEmployeeBank;
import com.edupack.hr.context.services.Create.CreateEmployeeBankDetailes;
import org.springframework.stereotype.Service;

/**
 * @author knowhow
 * @Project IntelliJ IDEA
 * @Package com.edupack.hr.context.com.edupack.projects.services
 * @Date 15/11/2022
 */
@Service
public interface HumanResourceEmployeeBankService extends DomainService<HumanResourceEmployeeBank, CreateEmployeeBankDetailes, CreateEmployeeBankDetailes> {
    /* Created by knowhow on 15/11/2022 */

    HumanResourceEmployeeBank findByAccountNumber(long account_number);
}
 