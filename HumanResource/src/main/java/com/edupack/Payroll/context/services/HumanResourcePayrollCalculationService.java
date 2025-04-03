package com.edupack.Payroll.context.services;

import com.edupack.Hr.context.Models.HumanResourceEmployee;
import com.edupack.Payroll.context.Models.HumanResourcePayroll;
import com.edupack.Payroll.context.Models.HumanResourcePayrollItem;
import com.edupack.Payroll.context.Models.HumanResourcePayrollPayPeriod;

import java.util.List;

/**
 * @Author : Knowleldge Kwaramba
 * @Project : edupack-backend
 * @Package : com.edupack.Payroll.context.services
 * @DATE : 01/23/2025
 */
public interface HumanResourcePayrollCalculationService {
    HumanResourcePayroll generatePayrollForPayPeriod(HumanResourcePayrollPayPeriod payPeriod);
    List<HumanResourcePayrollItem> calculatePayForEmployee(HumanResourceEmployee employee, HumanResourcePayroll payroll);
}
