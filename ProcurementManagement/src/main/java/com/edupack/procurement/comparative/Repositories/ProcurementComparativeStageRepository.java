package com.edupack.procurement.comparative.Repositories;

import com.edupack.commons.jpa.BaseDao;
import com.edupack.procurement.comparative.Models.ProcurementComparativeStage;
import com.edupack.procurement.requisition.Models.ProcurementRequisitionStage;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

/**
 * @author knowhow
 * @Project IntelliJ IDEA
 * @Package com.edupack.procurement.comparative.repositories
 * @Date 16/11/2022
 */
@Repository
public interface ProcurementComparativeStageRepository extends BaseDao<ProcurementComparativeStage> {
    boolean existsByName(String name);
    boolean existsByNameAndIdIsNot(String name, Long id);

    ProcurementComparativeStage findByPriority(Integer priority);

    @Query(value = "Select min(priority) FROM ProcurementComparativeStage")
    public Integer min();

    @Query(value = "Select max(priority) FROM ProcurementRequisitionStage")
    public Integer max();

}
