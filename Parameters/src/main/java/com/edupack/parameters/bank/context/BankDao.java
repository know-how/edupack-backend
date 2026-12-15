package com.edupack.parameters.bank.context;

import com.edupack.commons.jpa.BaseDao;

import java.util.Optional;

/**
 * @author Knowledge Kwaramba
 * @created 24/09/2022 - 08:54
 * @project edupack-gateway
 */
public interface BankDao extends BaseDao<Bank> {

    boolean existsByNameOrCode(String name, String code);

    boolean existsByNameAndCodeAndIdIsNot(String name, String code, long id);

    Optional<Bank> findByCode(String code);

}
