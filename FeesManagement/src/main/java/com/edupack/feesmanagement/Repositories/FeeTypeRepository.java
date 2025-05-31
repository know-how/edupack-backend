package com.edupack.feesmanagement.Repositories;

import com.edupack.commons.jpa.BaseDao;
import com.edupack.feesmanagement.Models.FeeType;
import org.springframework.stereotype.Repository;

/**
 * @Author : Knowleldge Kwaramba
 * @Project : edupack-backend
 * @Package : com.edupack.feesmanagement.Repositories
 * @DATE : 04/28/2025
 */
@Repository
public interface FeeTypeRepository extends BaseDao<FeeType> {
    boolean existsByName(String name);
    boolean existsByNameAndIdIsNot(String name, Long id);
}
