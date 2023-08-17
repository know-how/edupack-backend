package com.edupack.procurement.requisition.Repositories;

import com.edupack.commons.jpa.BaseDao;
import com.edupack.hr.context.models.HumanResourceEmployee;
import com.edupack.procurement.requisition.Models.ProcurementRequisitionApprover;
import com.edupack.procurement.requisition.Models.ProcurementRequisitionStage;
import org.springframework.stereotype.Repository;

/**
 * @author knowhow
 * @Project IntelliJ IDEA
 * @Package com.edupack.procurement.requisition.repositories
 * @Date 17/11/2022
 */
@Repository
public interface RequisitionApproverRepository extends BaseDao<ProcurementRequisitionApprover> {
    boolean existsByStageAndApprover(ProcurementRequisitionStage stage, HumanResourceEmployee approver);
    boolean existsByStageAndApproverAndIdIsNot(ProcurementRequisitionStage stage, HumanResourceEmployee approver, long id);

}
