package com.edupack.Payroll.context.services;

import com.edupack.Payroll.context.Models.HumanResourcePayrollSetting;
import com.edupack.Payroll.context.services.commands.CreatePayrollSetting;
import com.edupack.commons.service.DomainService;

/**
 * @author knowhow
 * @Project edupack-backend
 * @Package com.edupack.Payroll.context.services
 * @Date 25/09/2023
 */

public interface HumanResourcePayrollSettingService extends DomainService<HumanResourcePayrollSetting, CreatePayrollSetting, CreatePayrollSetting> {
}
