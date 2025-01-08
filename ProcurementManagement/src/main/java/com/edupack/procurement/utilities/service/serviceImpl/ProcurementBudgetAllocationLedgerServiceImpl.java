package com.edupack.procurement.utilities.service.serviceImpl;

import com.edupack.Hr.context.Repositories.HumanResourceDepartmentRepository;
import com.edupack.commons.exceptions.RecordNotFoundException;
import com.edupack.procurement.utilities.Entity.ProcurementBudgetAllocationLedger;
import com.edupack.procurement.utilities.Entity.ProcurementBudgetBalance;
import com.edupack.procurement.utilities.commands.CreateAllocationLedger;
import com.edupack.procurement.utilities.commands.CreateBudgetBalance;
import com.edupack.procurement.utilities.repository.ProcurementBudgetAllocationLedgerRepository;
import com.edupack.procurement.utilities.repository.ProcurementBudgetBalanceRepository;
import com.edupack.procurement.utilities.service.ProcurementBudgetAllocationLedgerService;
import com.edupack.commons.exceptions.InvalidRequestException;
import com.edupack.commons.service.DomainServiceImpl;
import jakarta.transaction.Transactional;
import lombok.extern.slf4j.Slf4j;
import lombok.val;


import static com.edupack.commons.validations.Validations.validate;

/**
 * @author knowhow
 * @Project IntelliJ IDEA
 * @Package com.edupack.procurement.common.service.serviceImpl
 * @Date 17/11/2022
 */
@Slf4j
@Transactional
public class ProcurementBudgetAllocationLedgerServiceImpl extends DomainServiceImpl<ProcurementBudgetAllocationLedger, CreateAllocationLedger, CreateAllocationLedger> implements ProcurementBudgetAllocationLedgerService {
    /* Created by knowhow on 17/11/2022 */

    private final ProcurementBudgetAllocationLedgerRepository procurementBudgetAllocationLedgerRepository;
    private final ProcurementBudgetBalanceRepository procurementBudgetBalanceRepository;
    private final HumanResourceDepartmentRepository humanResourceDepartmentRepository;

    public ProcurementBudgetAllocationLedgerServiceImpl(ProcurementBudgetAllocationLedgerRepository procurementBudgetAllocationLedgerRepository,
                                                        ProcurementBudgetBalanceRepository procurementBudgetBalanceRepository, HumanResourceDepartmentRepository humanResourceDepartmentRepository) {
        super(procurementBudgetAllocationLedgerRepository);
        this.procurementBudgetAllocationLedgerRepository = procurementBudgetAllocationLedgerRepository;
        this.procurementBudgetBalanceRepository = procurementBudgetBalanceRepository;
        this.humanResourceDepartmentRepository = humanResourceDepartmentRepository;
    }

    @Override
    public ProcurementBudgetAllocationLedger create(CreateAllocationLedger createAllocationLedger) {
        try {
            validate(createAllocationLedger);
            val transaction =ProcurementBudgetAllocationLedger.fromCommand(createAllocationLedger);
            val department = humanResourceDepartmentRepository.findById(createAllocationLedger.getDepartment())
                    .orElseThrow(()->new RecordNotFoundException("Department not found"));
            val balance = procurementBudgetBalanceRepository.findByDepartment(department);
            CreateBudgetBalance createBudgetBalance = new CreateBudgetBalance();
            createBudgetBalance.setDepartment(createAllocationLedger.getDepartment());

            if (balance != null) {
//                balance.setBalance(BigDecimal.valueOf(balance.getBalance()).add(BigDecimal.valueOf(createAllocationLedger.getCredit())));
                balance.update(createBudgetBalance);
                procurementBudgetBalanceRepository.save(balance);

            }
            else {
                createBudgetBalance.setBalance(createAllocationLedger.getCredit());
                val new_balance= ProcurementBudgetBalance.fromCommand(createBudgetBalance);
                new_balance.setBalance(createAllocationLedger.getCredit());
                procurementBudgetBalanceRepository.save(new_balance);
            }
            return procurementBudgetAllocationLedgerRepository.save(transaction);

        }
        catch (Exception ex){
            log.error("### Error message : {}", ex.getMessage());
            log.error("### Error : ", ex);
            throw new InvalidRequestException("Error creating record");
        }
    }

    @Override
    public ProcurementBudgetAllocationLedger update(CreateAllocationLedger createAllocationLedger) {
        return null;
    }

    @Override
    protected Class<ProcurementBudgetAllocationLedger> getEntityClass() {
        return null;
    }
}
 