package com.edupack.Hr.context.repositories;

import com.edupack.commons.jpa.BaseDao;
import com.edupack.Hr.context.models.HumanResourceEmployeeBank;
import org.springframework.stereotype.Repository;

import java.util.Optional;

/**
 * @author knowhow
 * @Project IntelliJ IDEA
 * @Package com.edupack.hr.context.repositories
 * @Date 15/11/2022
 */
@Repository
public interface HumanResourceEmployeeBankRepository extends BaseDao<HumanResourceEmployeeBank> {
    boolean existsByAccountNumberAndAccountName(long accountNumber, String accountName);
    boolean existsByAccountNumberAndIdIsNot(long accountNumber, long id);

    Optional<HumanResourceEmployeeBank> findByAccountNumber(long accountNumber);
}
