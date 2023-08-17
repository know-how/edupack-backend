package com.edupack.procurement.orders.repositories;

import com.edupack.commons.jpa.BaseDao;
import com.edupack.procurement.orders.models.ProcurementOrderStage;
import org.springframework.stereotype.Repository;

/**
 * @author knowhow
 * @Project IntelliJ IDEA
 * @Package com.edupack.procurement.orders.repositories
 * @Date 16/11/2022
 */
@Repository
public interface OrderStageRepository extends BaseDao<ProcurementOrderStage> {
    boolean existsByName(String name);
    boolean existsByNameAndIdIsNot(String name, long id);
}
