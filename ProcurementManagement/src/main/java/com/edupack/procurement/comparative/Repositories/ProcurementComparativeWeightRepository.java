package com.edupack.procurement.comparative.Repositories;

import com.edupack.commons.jpa.BaseDao;
import com.edupack.procurement.comparative.Models.ProcurementComparativeWeight;
import org.springframework.stereotype.Repository;

/**
 * @author knowhow
 * @Project edupack-backend
 * @Package com.edupack.procurement.comparative.Repositories
 * @Date 24/10/2023
 */
@Repository
public interface ProcurementComparativeWeightRepository extends BaseDao<ProcurementComparativeWeight> {
    boolean existsByName(String name);
    boolean existsByNameAndIdIsNot(String name, Long id);
}
