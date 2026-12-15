package com.edupack.procurement.Repositories;

import com.edupack.commons.jpa.BaseDao;
import com.edupack.procurement.Model.ProcurementOrderCondition;

import java.util.List;

public interface ProcurementOrderConditionRepository extends BaseDao<ProcurementOrderCondition> {

    List<ProcurementOrderCondition> findByHeaderIdOrderByIdAsc(Long orderId);
}
