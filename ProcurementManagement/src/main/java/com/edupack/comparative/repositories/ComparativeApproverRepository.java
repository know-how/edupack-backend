package com.edupack.comparative.repositories;

import com.edupack.commons.jpa.BaseDao;
import com.edupack.comparative.models.ProcurementComparativeApprover;
import com.edupack.comparative.models.ProcurementComparativeStage;
import com.edupack.hr.context.models.HumanResourceEmployee;
import org.springframework.stereotype.Repository;

/**
 * @author knowhow
 * @Project IntelliJ IDEA
 * @Package com.edupack.comparative.repositories
 * @Date 16/11/2022
 */
@Repository
public interface ComparativeApproverRepository extends BaseDao<ProcurementComparativeApprover> {
    boolean existsByStageAndApprover(ProcurementComparativeStage stage, HumanResourceEmployee approver);
    boolean existsByStageAndApproverAndIdIsNot(long stage, long approver, long id);
}
