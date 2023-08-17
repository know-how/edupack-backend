package com.edupack.procurement.comparative.repositories;

import com.edupack.commons.jpa.BaseDao;
import com.edupack.procurement.comparative.models.ProcurementComparativeStage;
import org.springframework.stereotype.Repository;

/**
 * @author knowhow
 * @Project IntelliJ IDEA
 * @Package com.edupack.procurement.comparative.repositories
 * @Date 16/11/2022
 */
@Repository
public interface ProcurementComparativeStageRepository extends BaseDao<ProcurementComparativeStage> {
    boolean existsByName(String name);
    boolean existsByNameAndIdIsNot(String name, long id);
}
