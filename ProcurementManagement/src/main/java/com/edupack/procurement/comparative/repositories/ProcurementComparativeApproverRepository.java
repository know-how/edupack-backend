package com.edupack.procurement.comparative.repositories;

import com.edupack.commons.jpa.BaseDao;
import com.edupack.procurement.comparative.models.ProcurementComparativeApprover;
import com.edupack.procurement.comparative.models.ProcurementComparativeStage;
import com.edupack.Hr.context.Models.HumanResourceEmployee;
import org.springframework.stereotype.Repository;

/**
 * @author knowhow
 * @Project IntelliJ IDEA
 * @Package com.edupack.procurement.comparative.repositories
 * @Date 16/11/2022
 */
@Repository
public interface ProcurementComparativeApproverRepository extends BaseDao<ProcurementComparativeApprover> {
    boolean existsByStageAndApprover(ProcurementComparativeStage stage, HumanResourceEmployee approver);
    boolean existsByStageAndApproverAndIdIsNot(long stage, long approver, long id);
}
