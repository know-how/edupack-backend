package com.edupack.Payroll.context.services;

import com.edupack.Payroll.context.Models.HumanResourcePayrollTaxBracket;
import com.edupack.Payroll.context.services.commands.CreateTaxBracket;
import com.edupack.commons.service.DomainService;

/**
 * @Author : Knowleldge Kwaramba
 * @Project : edupack-backend
 * @Package : com.edupack.Payroll.context.services
 * @DATE : 01/23/2025
 */
public interface HumanResourcePayrollTaxBracketService extends DomainService<HumanResourcePayrollTaxBracket, CreateTaxBracket,CreateTaxBracket> {
}
