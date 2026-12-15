package com.edupack.finops.repositories;

import com.edupack.commons.jpa.BaseDao;
import com.edupack.finops.models.ProcurementPurchaseOrderRecord;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ProcurementPurchaseOrderRecordRepository extends BaseDao<ProcurementPurchaseOrderRecord> {
    List<ProcurementPurchaseOrderRecord> findByDeletedFalseOrderByCreatedDateDesc();
}
