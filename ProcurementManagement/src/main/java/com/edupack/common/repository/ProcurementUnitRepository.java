package com.edupack.common.repository;

import com.edupack.common.Entity.ProcurementUnit;
import com.edupack.commons.jpa.BaseDao;
import org.springframework.stereotype.Repository;

/**
 * @author knowhow
 * @Project IntelliJ IDEA
 * @Package com.edupack.common.repository
 * @Date 17/11/2022
 */
@Repository
public interface ProcurementUnitRepository extends BaseDao<ProcurementUnit> {
    boolean existsByName(String name);
    boolean existsByNameAndIdIsNot(String name, long id);
}
