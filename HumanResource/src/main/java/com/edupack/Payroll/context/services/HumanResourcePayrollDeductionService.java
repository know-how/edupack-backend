package com.edupack.Payroll.context.services;

/**
 * @author knowhow
 * @Project edupack-backend
 * @Package com.edupack.Payroll.context.services
 * @Date 25/09/2023
 */

import com.edupack.Hr.context.Models.HumanResourceEmployee;
import com.edupack.Payroll.context.Models.HumanResourcePayrollContribution;
import com.edupack.Payroll.context.Models.HumanResourcePayrollDeduction;
import com.edupack.Payroll.context.services.commands.BatchEmployee;
import com.edupack.Payroll.context.services.commands.BatchEmployeeResponse;
import com.edupack.Payroll.context.services.commands.CreatePayrollDeduction;
import com.edupack.commons.service.DomainService;
import org.springframework.stereotype.Service;

import java.util.Collection;
import java.util.List;

public interface HumanResourcePayrollDeductionService extends DomainService<HumanResourcePayrollDeduction, CreatePayrollDeduction, CreatePayrollDeduction> {
    List<HumanResourcePayrollDeduction> getDeductionsByIds(List<Long> id);

    void createBatchEmployee(BatchEmployee batchEmployee);

    void removeBatchEmployee(Long componentId, List<Long> batchEmployee);

    Collection<HumanResourceEmployee> getEmployeesByPayComponent(Long payComponentId);

    HumanResourcePayrollDeduction getByEmployeeAndComponent(Long componentId, Long employeeId);
}
