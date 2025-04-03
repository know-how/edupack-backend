package com.edupack.Payroll.context.services;

import com.edupack.Payroll.context.Models.HumanResourcePayrollPayGrade;
import com.edupack.Payroll.context.services.commands.CreatePayGrade;
import com.edupack.commons.service.DomainService;

/**
 * @Author : Knowleldge Kwaramba
 * @Project : edupack-backend
 * @Package : com.edupack.Payroll.context.services
 * @DATE : 01/23/2025
 */
public interface HumanResourcePayrollPayGradeService extends DomainService<HumanResourcePayrollPayGrade, CreatePayGrade,CreatePayGrade> {
}
