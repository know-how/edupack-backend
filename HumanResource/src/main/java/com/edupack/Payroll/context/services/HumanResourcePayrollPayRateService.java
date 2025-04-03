package com.edupack.Payroll.context.services;

import com.edupack.Payroll.context.Models.HumanResourcePayrollPayRate;
import com.edupack.Payroll.context.services.commands.CreatePayRate;
import com.edupack.commons.service.DomainService;

/**
 * @Author : Knowleldge Kwaramba
 * @Project : edupack-backend
 * @Package : com.edupack.Payroll.context.services
 * @DATE : 01/22/2025
 */
public interface HumanResourcePayrollPayRateService extends DomainService<HumanResourcePayrollPayRate, CreatePayRate,CreatePayRate> {
}
