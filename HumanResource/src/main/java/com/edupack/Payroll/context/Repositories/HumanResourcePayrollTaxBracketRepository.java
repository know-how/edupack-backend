package com.edupack.Payroll.context.Repositories;

import com.edupack.Payroll.context.Models.HumanResourcePayrollTaxBracket;
import com.edupack.commons.jpa.BaseDao;
import org.springframework.stereotype.Repository;

/**
 * @Author : Knowleldge Kwaramba
 * @Project : edupack-backend
 * @Package : com.edupack.Payroll.context.Repositories
 * @DATE : 01/22/2025
 */
@Repository
public interface HumanResourcePayrollTaxBracketRepository extends BaseDao<HumanResourcePayrollTaxBracket> {
    boolean existsByTaxType(String taxType);
    boolean existsByTaxTypeAndIdIsNot(String taxType, Long id);
}
