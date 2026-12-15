package com.edupack.finops.repositories;

import com.edupack.commons.jpa.BaseDao;
import com.edupack.finops.models.ProcurementRequisitionRecord;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ProcurementRequisitionRecordRepository extends BaseDao<ProcurementRequisitionRecord> {
    List<ProcurementRequisitionRecord> findByDeletedFalseOrderByCreatedDateDesc();
}
