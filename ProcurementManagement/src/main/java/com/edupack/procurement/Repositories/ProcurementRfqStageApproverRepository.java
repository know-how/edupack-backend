package com.edupack.procurement.Repositories;

import com.edupack.commons.jpa.BaseDao;
import com.edupack.procurement.Model.ProcurementRfqStageApprover;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ProcurementRfqStageApproverRepository extends BaseDao<ProcurementRfqStageApprover> {

    List<ProcurementRfqStageApprover> findByStageIdOrderByIdAsc(Long stageId);
}
