package com.edupack.feesmanagement.Repositories;

import com.edupack.commons.jpa.BaseDao;
import com.edupack.feesmanagement.Models.FeeItem;
import com.edupack.feesmanagement.Models.FeeStructureItem;
import org.springframework.stereotype.Repository;

/**
 * @Author : Knowleldge Kwaramba
 * @Project : edupack-backend
 * @Package : com.edupack.feesmanagement.Repositories
 * @DATE : 04/28/2025
 */
@Repository
public interface FeeItemRepository extends BaseDao<FeeItem> {
    boolean existsByFeeCode(String code);
    boolean existsByFeeCodeAndIdIsNot(String name, Long id);
}
