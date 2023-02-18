package com.edupack.common.service.serviceImpl;

import com.edupack.common.Entity.ProcurementBudgetAllocationLedger;
import com.edupack.common.Entity.ProcurementBudgetBalance;
import com.edupack.common.commands.CreateAllocationLedger;
import com.edupack.common.commands.CreateBudgetBalance;
import com.edupack.common.repository.ProcurementBudgetAllocationLedgerRepository;
import com.edupack.common.repository.ProcurementBudgetBalanceRepository;
import com.edupack.common.service.ProcurementBudgetAllocationLedgerService;
import com.edupack.commons.exceptions.InvalidRequestException;
import com.edupack.commons.service.DomainServiceImpl;
import lombok.extern.slf4j.Slf4j;
import lombok.val;

import javax.transaction.Transactional;

import java.math.BigDecimal;

import static com.edupack.commons.validations.Validations.validate;

/**
 * @author knowhow
 * @Project IntelliJ IDEA
 * @Package com.edupack.common.service.serviceImpl
 * @Date 17/11/2022
 */
@Slf4j
@Transactional
public class ProcurementBudgetAllocationLedgerServiceImpl extends DomainServiceImpl<ProcurementBudgetAllocationLedger, CreateAllocationLedger, CreateAllocationLedger> implements ProcurementBudgetAllocationLedgerService {
    /* Created by knowhow on 17/11/2022 */

    private final ProcurementBudgetAllocationLedgerRepository procurementBudgetAllocationLedgerRepository;
    private final ProcurementBudgetBalanceRepository procurementBudgetBalanceRepository;

    public ProcurementBudgetAllocationLedgerServiceImpl(ProcurementBudgetAllocationLedgerRepository procurementBudgetAllocationLedgerRepository,
                                                        ProcurementBudgetBalanceRepository procurementBudgetBalanceRepository) {
        super(procurementBudgetAllocationLedgerRepository);
        this.procurementBudgetAllocationLedgerRepository = procurementBudgetAllocationLedgerRepository;
        this.procurementBudgetBalanceRepository = procurementBudgetBalanceRepository;
    }

    @Override
    public ProcurementBudgetAllocationLedger create(CreateAllocationLedger createAllocationLedger) {
        try {
            validate(createAllocationLedger);
            val transaction =ProcurementBudgetAllocationLedger.fromCommand(createAllocationLedger);
            val balance = procurementBudgetBalanceRepository.findByDepartment(createAllocationLedger.getDepartment());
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
 