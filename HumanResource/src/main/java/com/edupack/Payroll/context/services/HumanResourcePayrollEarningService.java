package com.edupack.Payroll.context.services;

import com.edupack.Payroll.context.Models.HumanResourcePayrollEarning;
import com.edupack.Payroll.context.services.commands.CreatePayrollEarning;
import com.edupack.commons.service.DomainService;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * @author knowhow
 * @Project edupack-backend
 * @Package com.edupack.Payroll.context.services
 * @Date 25/09/2023
 */
@Service
public interface HumanResourcePayrollEarningService extends DomainService<HumanResourcePayrollEarning, CreatePayrollEarning, CreatePayrollEarning> {
    List<HumanResourcePayrollEarning> getEarningsByIds(List<Long> id);
}
