package com.edupack.procurement.requisition.Repositories;

import com.edupack.procurement.utilities.Entity.ProcurementCategory;
import com.edupack.procurement.utilities.Entity.ProcurementUnit;
import com.edupack.commons.jpa.BaseDao;
import com.edupack.procurement.requisition.Models.ProcurementRequisition;
import org.springframework.stereotype.Repository;

/**
 * @author knowhow
 * @Project IntelliJ IDEA
 * @Package com.edupack.procurement.requisition.repositories
 * @Date 17/11/2022
 */
@Repository
public interface ProcurementRequisitionRepository extends BaseDao<ProcurementRequisition> {
    boolean existsByNameAndCategoryAndUnit(String name, ProcurementCategory category, ProcurementUnit unit);
}
