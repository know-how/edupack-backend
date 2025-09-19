package com.edupack.Payroll.context.services;

import com.edupack.Hr.context.Models.HumanResourceEmployee;
import com.edupack.Payroll.context.Models.HumanResourcePayrollContribution;
import com.edupack.Payroll.context.Models.HumanResourcePayrollDeduction;
import com.edupack.Payroll.context.services.commands.BatchEmployee;
import com.edupack.Payroll.context.services.commands.BatchEmployeeResponse;
import com.edupack.Payroll.context.services.commands.CreateContribution;
import com.edupack.commons.service.DomainService;

import java.util.Collection;
import java.util.List;

/**
 * @Author : Knowleldge Kwaramba
 * @Project : edupack-backend
 * @Package : com.edupack.Payroll.context.services
 * @DATE : 01/23/2025
 */
public interface HumanResourcePayrollContributionService extends DomainService<HumanResourcePayrollContribution, CreateContribution,CreateContribution> {

    List<HumanResourcePayrollContribution> getContributionsByIds(List<Long> id);

    void createBatchEmployee(BatchEmployee batchEmployee);

    void removeBatchEmployee(Long componentId, List<Long> batchEmployee);

    Collection<HumanResourceEmployee> getEmployeesByPayComponent(Long payComponentId);

    HumanResourcePayrollContribution getByEmployeeAndComponent(Long componentId, Long employeeId);
}
