package com.edupack.parameters.edupackaccount.context;

import com.edupack.commons.jpa.BaseDao;

import java.util.Optional;

public interface SchoolAccountDao extends BaseDao<SchoolAccount> {

    boolean existsByAccountNumberAndBank(String accountNumber, String bank);

    Optional<SchoolAccount> findByAccountNumberAndBank(String accountNumber, String bank);

}
