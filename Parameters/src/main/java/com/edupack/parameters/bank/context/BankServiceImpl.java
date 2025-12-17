package com.edupack.parameters.bank.context;

import com.edupack.commons.exceptions.InvalidRequestException;
import com.edupack.commons.exceptions.RecordNotFoundException;
import com.edupack.commons.service.DomainServiceImpl;
import lombok.extern.slf4j.Slf4j;
import lombok.val;
import org.springframework.stereotype.Service;

//import static com.edupack.commons.validations.Validations.validate;

/**
 * @author Knowledge Kwaramba
 * @created 24/09/2022 - 08:54
 * @project edupack-gateway
 */

@Service
@Slf4j
class BankServiceImpl extends DomainServiceImpl<Bank,
        BankCommand, BankCommand> implements BankService {

    private final BankDao bankDao;

    BankServiceImpl(BankDao bankDao) {
        super(bankDao);
        this.bankDao = bankDao;
    }

    @Override
    protected Class<Bank> getEntityClass() {
        return Bank.class;
    }

    @Override
    public Bank create(BankCommand createDto) {

//        validate(createDto);

        val detailsExists = bankDao.existsByNameOrCode(createDto.getName(), createDto.getCode());

        if(detailsExists){
            throw new InvalidRequestException("Bank Sort Code with the same name or code already exists");
        }

        val bank = Bank.fromCommand(createDto);

        return bankDao.save(bank);
    }

    @Override
    public Bank update(BankCommand updateDto) {

//        validate(updateDto);

        val detailsExists = bankDao.existsByNameAndCodeAndIdIsNot(updateDto.getName(), updateDto.getCode(), updateDto.getId());

        if(detailsExists){
            throw new InvalidRequestException("Bank Sort Code with the same name or code already exists");
        }

        val bank = findById(updateDto.getId());

        bank.update(updateDto);

        return bankDao.save(bank);
    }

    @Override
    public void delete(long id) {
        super.delete(id);
    }

    @Override
    public Bank findByCode(String bankCode) {
        return bankDao.findByCode(bankCode)
                .orElseThrow(()-> new RecordNotFoundException("Bank record was not found"));
    }
}
