package com.edupack.Hr.context.services.serviceImpl;

import com.edupack.commons.exceptions.InvalidRequestException;
import com.edupack.commons.exceptions.RecordNotFoundException;
import com.edupack.commons.service.DomainServiceImpl;
import com.edupack.Hr.context.Models.HumanResourceEmployeeBank;
import com.edupack.Hr.context.Repositories.HumanResourceEmployeeBankRepository;
import com.edupack.Hr.context.services.commands.CreateEmployeeBankDetailes;
import com.edupack.Hr.context.services.HumanResourceEmployeeBankService;
import com.edupack.Hr.context.services.HumanResourceEmployeeService;
import com.edupack.parameters.bank.context.BankService;
import lombok.extern.slf4j.Slf4j;
import lombok.val;
import org.springframework.stereotype.Service;

import static com.edupack.commons.validations.Validations.validate;

/**
 * @author knowhow
 * @Project IntelliJ IDEA
 * @Package com.edupack.hr.context.com.edupack.projects.services.serviceImpl
 * @Date 15/11/2022
 */
@Slf4j
@Service
public class HumanResourceEmployeeBankServiceImpl extends DomainServiceImpl<HumanResourceEmployeeBank, CreateEmployeeBankDetailes,CreateEmployeeBankDetailes>
implements HumanResourceEmployeeBankService {
    /* Created by knowhow on 15/11/2022 */

    private final HumanResourceEmployeeBankRepository humanResourceEmployeeBankRepository;
    private final HumanResourceEmployeeService humanResourceEmployeeService;
    private final BankService bankService;

    public HumanResourceEmployeeBankServiceImpl(HumanResourceEmployeeBankRepository humanResourceEmployeeBankRepository, HumanResourceEmployeeService humanResourceEmployeeService, BankService bankService) {
        super(humanResourceEmployeeBankRepository);
        this.humanResourceEmployeeBankRepository = humanResourceEmployeeBankRepository;
        this.humanResourceEmployeeService = humanResourceEmployeeService;
        this.bankService = bankService;
    }

    @Override
    public HumanResourceEmployeeBank create(CreateEmployeeBankDetailes createEmployeeBankDetailes) {
        try {
            validate(createEmployeeBankDetailes);
            val employee = humanResourceEmployeeService.findById(createEmployeeBankDetailes.getEmployee());
            val bank = bankService.findById(createEmployeeBankDetailes.getBank());
            if(humanResourceEmployeeBankRepository.existsByAccountNumberAndAccountName( createEmployeeBankDetailes.getAccountNumber(), createEmployeeBankDetailes.getAccountName())){
                throw new InvalidRequestException("Employee Bank details already exists");
            }
            val employee_bank = HumanResourceEmployeeBank.fromCommand(createEmployeeBankDetailes);
            employee_bank.setBank(bank);
            employee_bank.setEmployee(employee);
            return humanResourceEmployeeBankRepository.save(employee_bank);
        }catch (Exception ex) {
            log.error("### Error message : {}", ex.getMessage());
            log.error("### Error : ", ex);
            throw new InvalidRequestException("Error creating record");
        }
    }

    @Override
    public HumanResourceEmployeeBank update(CreateEmployeeBankDetailes updateEmployeeBankDetailes) {
        try {
            validate(updateEmployeeBankDetailes);
            if(humanResourceEmployeeBankRepository.existsByAccountNumberAndIdIsNot(updateEmployeeBankDetailes.getAccountNumber(),updateEmployeeBankDetailes.getId())){
                throw new InvalidRequestException("Bank account already exists");
            }
            val bank = findById(updateEmployeeBankDetailes.getId());
            bank.update(updateEmployeeBankDetailes);
            return humanResourceEmployeeBankRepository.save(bank);
        }catch (Exception ex) {
            log.error("### Error message : {}", ex.getMessage());
            log.error("### Error : ", ex);
            throw new InvalidRequestException("Error updating record");
        }
    }

    @Override
    protected Class<HumanResourceEmployeeBank> getEntityClass() {
        return null;
    }

    @Override
    public HumanResourceEmployeeBank findByAccountNumber(long account_number) {
        return humanResourceEmployeeBankRepository.findByAccountNumber(account_number)
                .orElseThrow(()-> new RecordNotFoundException("Bank record was not found"));
    }
}
 