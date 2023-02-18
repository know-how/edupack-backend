package com.edupack.requisition.repositories;

import com.edupack.common.Entity.ProcurementCategory;
import com.edupack.common.Entity.ProcurementUnit;
import com.edupack.commons.jpa.BaseDao;
import com.edupack.requisition.models.ProcurementRequisition;
import org.springframework.stereotype.Repository;

/**
 * @author knowhow
 * @Project IntelliJ IDEA
 * @Package com.edupack.requisition.repositories
 * @Date 17/11/2022
 */
@Repository
public interface ProcurementRequisitionRepository extends BaseDao<ProcurementRequisition> {
    boolean existsByNameAndCategoryAndUnit(String name, ProcurementCategory category, ProcurementUnit unit);
}
