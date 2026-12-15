package com.edupack.procurement.Repositories;

import com.edupack.commons.jpa.BaseDao;
import com.edupack.procurement.Model.ProcurementRequisitionStageApprover;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ProcurementRequisitionStageApproverRepository
        extends BaseDao<ProcurementRequisitionStageApprover> {

    List<ProcurementRequisitionStageApprover> findByStageIdOrderByIdAsc(Long stageId);
}
