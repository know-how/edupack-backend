package com.edupack.parameters.edupackaccount.context;

import com.edupack.commons.exceptions.InvalidRequestException;
import com.edupack.commons.service.DomainServiceImpl;
import lombok.extern.slf4j.Slf4j;
import lombok.val;
import org.springframework.stereotype.Service;

//import static com.edupack.commons.validations.Validations.validate;


@Slf4j
@Service
class SchoolAccountServiceImpl extends DomainServiceImpl<SchoolAccount, CreateSchoolAccountCommand,
        UpdateSchoolAccountCommand> implements SchoolAccountService {

    private final SchoolAccountDao schoolAccountDao;

    public SchoolAccountServiceImpl(SchoolAccountDao schoolAccountDao) {
        super(schoolAccountDao);
        this.schoolAccountDao = schoolAccountDao;
    }

    @Override
    public SchoolAccount create(CreateSchoolAccountCommand createDto) {

//        validate(createDto);

        val accountExists = schoolAccountDao.existsByAccountNumberAndBank(createDto.getAccountNumber(), createDto.getBank());

        if(accountExists){
            throw new InvalidRequestException("A edupack account with the same details already exists");
        }

        val edupackAccount = SchoolAccount.fromCommand(createDto);

        val persistedEdupackAccount = schoolAccountDao.save(edupackAccount);

        log.debug("### Edupack account created successfully");

        return persistedEdupackAccount;
    }

    @Override
    public SchoolAccount update(UpdateSchoolAccountCommand updateDto) {

//        validate(updateDto);

        schoolAccountDao.findByAccountNumberAndBank(updateDto.getAccountNumber(), updateDto.getBank())
                .filter(edupackAccount -> edupackAccount.getId() != updateDto.getId())
                .ifPresent(edupackAccount -> {
                    throw new InvalidRequestException("Edupack account with the same details already exist");
                });

        val edupackAccount = findById(updateDto.getId());

        edupackAccount.update(updateDto);

        val persistedEdupackAccount = schoolAccountDao.save(edupackAccount);

        log.debug("### Edupack account updated successfully");

        return persistedEdupackAccount;
    }

    @Override
    protected Class<SchoolAccount> getEntityClass() {
        return SchoolAccount.class;
    }
}
