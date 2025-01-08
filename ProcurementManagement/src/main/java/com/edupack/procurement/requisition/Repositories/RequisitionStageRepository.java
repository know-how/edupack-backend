package com.edupack.procurement.requisition.Repositories;

import com.edupack.commons.jpa.BaseDao;
import com.edupack.procurement.requisition.Models.ProcurementRequisitionStage;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

/**
 * @author knowhow
 * @Project IntelliJ IDEA
 * @Package com.edupack.procurement.requisition.repositories
 * @Date 16/11/2022
 */
@Repository
public interface RequisitionStageRepository extends BaseDao<ProcurementRequisitionStage> {
    boolean existsByName(String name);

    ProcurementRequisitionStage findByPriority(Integer priority);

    @Query(value = "Select min(priority) FROM ProcurementRequisitionStage")
    public Integer min();

    @Query(value = "Select max(priority) FROM ProcurementRequisitionStage")
    public Integer max();

    boolean existsByNameAndIdIsNot(String name, Long id);
}
