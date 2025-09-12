package com.edupack.Payroll.context.services;

/**
 * @author knowhow
 * @Project edupack-backend
 * @Package com.edupack.Payroll.context.services
 * @Date 25/09/2023
 */

import com.edupack.Payroll.context.Models.HumanResourcePayrollDeduction;
import com.edupack.Payroll.context.services.commands.BatchEmployee;
import com.edupack.Payroll.context.services.commands.BatchEmployeeResponse;
import com.edupack.Payroll.context.services.commands.CreatePayrollDeduction;
import com.edupack.commons.service.DomainService;
import org.springframework.stereotype.Service;

import java.util.List;

public interface HumanResourcePayrollDeductionService extends DomainService<HumanResourcePayrollDeduction, CreatePayrollDeduction, CreatePayrollDeduction> {
    List<HumanResourcePayrollDeduction> getDeductionsByIds(List<Long> id);

    BatchEmployeeResponse createBatchEmployee(BatchEmployee batchEmployee);
}
