package com.edupack.procurement.Repositories;

import com.edupack.commons.jpa.BaseDao;
import com.edupack.procurement.Model.ProcurementRfqStage;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ProcurementRfqStageRepository extends BaseDao<ProcurementRfqStage> {

    List<ProcurementRfqStage> findByDeletedFalseOrderByPriorityAscIdAsc();

    Optional<ProcurementRfqStage> findFirstByDeletedFalseOrderByPriorityAscIdAsc();
}
