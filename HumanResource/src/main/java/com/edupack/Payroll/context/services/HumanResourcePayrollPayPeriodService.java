package com.edupack.Payroll.context.services;

import com.edupack.Payroll.context.Models.HumanResourcePayrollPayPeriod;
import com.edupack.Payroll.context.services.commands.CreatePayPeriod;
import com.edupack.commons.service.DomainService;

/**
 * @Author : Knowleldge Kwaramba
 * @Project : edupack-backend
 * @Package : com.edupack.Payroll.context.services
 * @DATE : 01/22/2025
 */
public interface HumanResourcePayrollPayPeriodService extends DomainService<HumanResourcePayrollPayPeriod, CreatePayPeriod,CreatePayPeriod> {
}
