package com.edupack.Payroll.context.services;

import com.edupack.Payroll.context.Models.HumanResourcePayroll;
import com.edupack.Payroll.context.services.commands.CreatePayroll;
import com.edupack.commons.service.DomainService;
import org.springframework.stereotype.Service;

/**
 * @author knowhow
 * @Project edupack-backend
 * @Package com.edupack.Payroll.context.services
 * @Date 25/09/2023
 */

public interface HumanResourcePayrollService extends DomainService<HumanResourcePayroll, CreatePayroll,CreatePayroll> {
}
