package com.edupack.Payroll.context.services;

import com.edupack.Payroll.context.Models.HumanResourcePayrollTimeOffType;
import com.edupack.Payroll.context.services.commands.CreateTimeOff;
import com.edupack.Payroll.context.services.commands.CreateTimeOffType;
import com.edupack.commons.service.DomainService;

/**
 * @Author : Knowleldge Kwaramba
 * @Project : edupack-backend
 * @Package : com.edupack.Payroll.context.services
 * @DATE : 01/23/2025
 */
public interface HumanResourcePayrollTimeOffTypeService extends DomainService<HumanResourcePayrollTimeOffType, CreateTimeOffType,CreateTimeOffType> {
}
