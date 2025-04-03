package com.edupack.Payroll.context.services;

import com.edupack.Payroll.context.Models.HumanResourcePayrollItem;
import com.edupack.Payroll.context.services.commands.CreateContribution;
import com.edupack.Payroll.context.services.commands.CreatePayrollItem;
import com.edupack.commons.service.DomainService;

/**
 * @Author : Knowleldge Kwaramba
 * @Project : edupack-backend
 * @Package : com.edupack.Payroll.context.services
 * @DATE : 01/22/2025
 */
public interface HumanResourcePayrollItemService extends DomainService<HumanResourcePayrollItem, CreatePayrollItem, CreatePayrollItem> {
}
