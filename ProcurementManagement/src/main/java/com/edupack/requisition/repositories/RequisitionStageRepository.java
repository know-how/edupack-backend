package com.edupack.requisition.repositories;

import com.edupack.commons.jpa.BaseDao;
import com.edupack.requisition.models.ProcurementRequisitionStage;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.Optional;

/**
 * @author knowhow
 * @Project IntelliJ IDEA
 * @Package com.edupack.requisition.repositories
 * @Date 16/11/2022
 */
@Repository
public interface RequisitionStageRepository extends BaseDao<ProcurementRequisitionStage> {
    boolean existsByName(String name);

    ProcurementRequisitionStage findByPriority(int priority);

    @Query(value = "Select min(priority) FROM ProcurementRequisitionStage")
    public Integer min();

    @Query(value = "Select max(priority) FROM ProcurementRequisitionStage")
    public Integer max();

    boolean existsByNameAndIdIsNot(String name, long id);
}
