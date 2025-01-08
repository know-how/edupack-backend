package com.edupack.procurement.utilities.service.serviceImpl;

import com.edupack.Hr.context.Repositories.HumanResourceDepartmentRepository;
import com.edupack.commons.exceptions.RecordNotFoundException;
import com.edupack.procurement.utilities.Entity.ProcurementBudgetBalance;
import com.edupack.procurement.utilities.commands.CreateBudgetBalance;
import com.edupack.commons.exceptions.InvalidRequestException;
import com.edupack.commons.service.DomainServiceImpl;
import com.edupack.procurement.utilities.repository.ProcurementBudgetBalanceRepository;
import com.edupack.procurement.utilities.service.ProcurementBudgetBalanceService;
import com.edupack.Hr.context.services.HumanResourceDepartmentService;
import lombok.extern.slf4j.Slf4j;
import lombok.val;
import org.springframework.stereotype.Service;

import static com.edupack.commons.validations.Validations.validate;

/**
 * @author knowhow
 * @Project IntelliJ IDEA
 * @Package com.edupack.procurement.common.service.serviceImpl
 * @Date 17/11/2022
 */
@Slf4j
@Service
public class ProcurementBudgetBalanceServiceImpl extends DomainServiceImpl<ProcurementBudgetBalance, CreateBudgetBalance, CreateBudgetBalance>
implements ProcurementBudgetBalanceService {
    /* Created by knowhow on 17/11/2022 */

    private final ProcurementBudgetBalanceRepository procurementBudgetAllocationRepository;
    private final HumanResourceDepartmentRepository humanResourceDepartmentRepository;

    public ProcurementBudgetBalanceServiceImpl(ProcurementBudgetBalanceRepository procurementBudgetAllocationRepository,
                                               HumanResourceDepartmentRepository humanResourceDepartmentRepository) {
        super(procurementBudgetAllocationRepository);
        this.procurementBudgetAllocationRepository = procurementBudgetAllocationRepository;
        this.humanResourceDepartmentRepository = humanResourceDepartmentRepository;
    }

    @Override
    public ProcurementBudgetBalance create(CreateBudgetBalance createBudgetBalance) {
        try {
            validate(createBudgetBalance);
            val department = humanResourceDepartmentRepository.findById(createBudgetBalance.getDepartment())
                    .orElseThrow(() -> new RecordNotFoundException("Department not found"));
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
    public ProcurementBudgetBalance findByDepartment(long departmentId) {
        val department = humanResourceDepartmentRepository.findById(departmentId)
                .orElseThrow(()->new RecordNotFoundException("Department not found"));
        return procurementBudgetAllocationRepository.findByDepartment(department);
    }
}
 