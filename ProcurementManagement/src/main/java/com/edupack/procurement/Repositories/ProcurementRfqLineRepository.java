package com.edupack.procurement.Repositories;

import com.edupack.commons.jpa.BaseDao;
import com.edupack.procurement.Model.ProcurementRfqLine;

import java.util.List;

public interface ProcurementRfqLineRepository extends BaseDao<ProcurementRfqLine> {

    List<ProcurementRfqLine> findByHeaderIdOrderByIdAsc(Long rfqId);

    List<ProcurementRfqLine> findByRequisitionLineId(Long requisitionLineId);
}
