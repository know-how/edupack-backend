package com.edupack.procurement.Repositories;

import com.edupack.commons.jpa.BaseDao;
import com.edupack.procurement.Model.ProcurementOrderLine;

import java.util.List;

public interface ProcurementOrderLineRepository extends BaseDao<ProcurementOrderLine> {

    List<ProcurementOrderLine> findByHeaderIdOrderByIdAsc(Long orderId);

    List<ProcurementOrderLine> findByRequisitionLineId(Long requisitionLineId);
}
