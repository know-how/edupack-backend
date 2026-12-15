package com.edupack.procurement.Repositories;

import com.edupack.commons.jpa.BaseDao;
import com.edupack.procurement.Model.ProcurementSupplierDocument;

import java.util.List;

public interface ProcurementSupplierDocumentRepository extends BaseDao<ProcurementSupplierDocument> {

    List<ProcurementSupplierDocument> findBySupplierIdAndDeletedFalseOrderByIdDesc(Long supplierId);

    long countBySupplierIdAndDeletedFalse(Long supplierId);
}
