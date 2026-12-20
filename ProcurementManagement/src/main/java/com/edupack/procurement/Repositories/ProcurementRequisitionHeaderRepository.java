package com.edupack.procurement.Repositories;

import com.edupack.commons.jpa.BaseDao;
import com.edupack.procurement.Model.ProcurementRequisitionHeader;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface ProcurementRequisitionHeaderRepository extends BaseDao<ProcurementRequisitionHeader> {

    Page<ProcurementRequisitionHeader> findByDeletedFalse(Pageable pageable);

    Page<ProcurementRequisitionHeader> findByStatusAndDeletedFalse(String status, Pageable pageable);

    List<ProcurementRequisitionHeader> findByDepartmentIdAndDeletedFalseOrderByRequisitionDateDesc(Long departmentId);

    long countByStatus(String status);

    boolean existsByStage_IdAndDeletedFalse(Long stageId);

    @Query("select r.status, count(r) from ProcurementRequisitionHeader r where r.deleted = false group by r.status")
    List<Object[]> countGroupedByStatus();
}
