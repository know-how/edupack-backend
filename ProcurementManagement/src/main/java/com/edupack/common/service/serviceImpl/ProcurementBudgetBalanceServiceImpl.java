package com.edupack.common.service.serviceImpl;

import com.edupack.common.Entity.ProcurementBudgetBalance;
import com.edupack.common.commands.CreateBudgetBalance;
import com.edupack.commons.exceptions.InvalidRequestException;
import com.edupack.commons.service.DomainServiceImpl;
import com.edupack.common.repository.ProcurementBudgetBalanceRepository;
import com.edupack.common.service.ProcurementBudgetBalanceService;
import com.edupack.hr.context.models.HumanResourceDepartment;
import com.edupack.hr.context.services.HumanResourceDepartmentService;
import com.edupack.hr.context.services.HumanResourceEmployeeService;
import lombok.extern.slf4j.Slf4j;
import lombok.val;

import static com.edupack.commons.validations.Validations.validate;

/**
 * @author knowhow
 * @Project IntelliJ IDEA
 * @Package com.edupack.common.service.serviceImpl
 * @Date 17/11/2022
 */
@Slf4j
public class ProcurementBudgetBalanceServiceImpl extends DomainServiceImpl<ProcurementBudgetBalance, CreateBudgetBalance, CreateBudgetBalance>
implements ProcurementBudgetBalanceService {
    /* Created by knowhow on 17/11/2022 */

    private final ProcurementBudgetBalanceRepository procurementBudgetAllocationRepository;
    private final HumanResourceDepartmentService humanResourceDepartmentService;

    public ProcurementBudgetBalanceServiceImpl(ProcurementBudgetBalanceRepository procurementBudgetAllocationRepository, HumanResourceDepartmentService humanResourceDepartmentService) {
        super(procurementBudgetAllocationRepository);
        this.procurementBudgetAllocationRepository = procurementBudgetAllocationRepository;
        this.humanResourceDepartmentService = humanResourceDepartmentService;
    }

    @Override
    public ProcurementBudgetBalance create(CreateBudgetBalance createBudgetBalance) {
        try {
            validate(createBudgetBalance);
            val department = humanResourceDepartmentService.findById(createBudgetBalance.getDepartment());
            val balance = ProcurementBudgetBalance.fromCommand(createBudgetBalance);
            balance.setDepartment(department);
            return procurementBudgetAllocationRepository.save(balance);

        }
        catch (Exception ex){
            log.error("### Error message : {}", ex.getMessage());
            log.error("### Error : ", ex);
            throw new InvalidRequestException("Error creating record");
        }
    }

    @Override
    public ProcurementBudgetBalance update(CreateBudgetBalance createBudgetBalance) {
        try {
            validate(createBudgetBalance);
            val balance = findById(createBudgetBalance.getId());
            balance.update(createBudgetBalance);
            return procurementBudgetAllocationRepository.save(balance);

        }
        catch (Exception ex){
            log.error("### Error message : {}", ex.getMessage());
            log.error("### Error : ", ex);
            throw new InvalidRequestException("Error updating record");
        }
    }

    @Override
    protected Class<ProcurementBudgetBalance> getEntityClass() {
        return null;
    }

    @Override
    public ProcurementBudgetBalance findByDepartment(long department) {
        return procurementBudgetAllocationRepository.findByDepartment(department);
    }
}
 