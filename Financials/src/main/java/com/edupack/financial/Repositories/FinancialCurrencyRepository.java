package com.edupack.financial.Repositories;

import com.edupack.commons.jpa.BaseDao;
import com.edupack.financial.Model.FinancialCurrency;
import org.springframework.stereotype.Repository;

/**
 * @Author : Knowleldge Kwaramba
 * @Project : edupack-backend
 * @Package : com.edupack.financial.Repositories
 * @DATE : 08/28/2025
 */
@Repository
public interface FinancialCurrencyRepository extends BaseDao<FinancialCurrency> {
    boolean existsByTitleOrCode(String name, String code);
    boolean existsByTitleOrCodeAndIdIsNot(String name, String code, Long id);
}
