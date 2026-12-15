package com.edupack.procurement.Repositories;

import com.edupack.commons.jpa.BaseDao;
import com.edupack.procurement.Model.ProcurementRfqResponse;

import java.util.List;

public interface ProcurementRfqResponseRepository extends BaseDao<ProcurementRfqResponse> {

    List<ProcurementRfqResponse> findByHeaderIdOrderByIdDesc(Long rfqId);

    List<ProcurementRfqResponse> findBySupplierIdOrderByIdDesc(Long supplierId);

    long countByHeaderId(Long rfqId);
}
