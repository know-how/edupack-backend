package com.edupack.procurement.Repositories;

import com.edupack.commons.jpa.BaseDao;
import com.edupack.procurement.Model.ProcurementRequisitionStage;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ProcurementRequisitionStageRepository extends BaseDao<ProcurementRequisitionStage> {

    List<ProcurementRequisitionStage> findByDeletedFalseOrderByPriorityAscIdAsc();

    Optional<ProcurementRequisitionStage> findFirstByDeletedFalseOrderByPriorityAscIdAsc();
}
