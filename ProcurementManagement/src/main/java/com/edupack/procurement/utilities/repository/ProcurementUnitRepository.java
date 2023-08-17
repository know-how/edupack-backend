package com.edupack.procurement.utilities.repository;

import com.edupack.procurement.utilities.Entity.ProcurementUnit;
import com.edupack.commons.jpa.BaseDao;
import org.springframework.stereotype.Repository;

/**
 * @author knowhow
 * @Project IntelliJ IDEA
 * @Package com.edupack.procurement.common.repository
 * @Date 17/11/2022
 */
@Repository
public interface ProcurementUnitRepository extends BaseDao<ProcurementUnit> {
    boolean existsByName(String name);
    boolean existsByNameAndIdIsNot(String name, long id);
}
