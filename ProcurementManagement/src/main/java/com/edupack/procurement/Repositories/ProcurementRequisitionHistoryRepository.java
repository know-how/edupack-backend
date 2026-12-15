package com.edupack.procurement.Repositories;

import com.edupack.commons.jpa.BaseDao;
import com.edupack.procurement.Model.ProcurementRequisitionHistory;

import java.util.List;

public interface ProcurementRequisitionHistoryRepository extends BaseDao<ProcurementRequisitionHistory> {

    List<ProcurementRequisitionHistory> findByRequisitionIdOrderByIdAsc(Long requisitionId);

    List<ProcurementRequisitionHistory> findByLineIdOrderByIdAsc(Long lineId);
}
