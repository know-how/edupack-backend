package com.edupack.procurement.Repositories;

import com.edupack.commons.jpa.BaseDao;
import com.edupack.procurement.Model.ProcurementRequisitionLine;

import java.util.List;

public interface ProcurementRequisitionLineRepository extends BaseDao<ProcurementRequisitionLine> {

    List<ProcurementRequisitionLine> findByHeaderIdOrderByIdAsc(Long headerId);

    List<ProcurementRequisitionLine> findByHeaderIdAndStatus(Long headerId, String status);

    List<ProcurementRequisitionLine> findByStatusOrderByIdAsc(String status);

    long countByHeaderIdAndStatus(Long headerId, String status);

    boolean existsByItemUnit_Id(Long itemUnitId);

    boolean existsByFundTypeIgnoreCaseAndDeletedFalse(String fundType);
}
