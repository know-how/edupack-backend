package com.edupack.requisition.repositories;

import com.edupack.commons.jpa.BaseDao;
import com.edupack.hr.context.models.HumanResourceEmployee;
import com.edupack.requisition.models.ProcurementRequisitionApprover;
import com.edupack.requisition.models.ProcurementRequisitionStage;
import org.springframework.stereotype.Repository;

/**
 * @author knowhow
 * @Project IntelliJ IDEA
 * @Package com.edupack.requisition.repositories
 * @Date 17/11/2022
 */
@Repository
public interface RequisitionApproverRepository extends BaseDao<ProcurementRequisitionApprover> {
    boolean existsByStageAndApprover(ProcurementRequisitionStage stage, HumanResourceEmployee approver);
    boolean existsByStageAndApproverAndIdIsNot(ProcurementRequisitionStage stage, HumanResourceEmployee approver, long id);

}
