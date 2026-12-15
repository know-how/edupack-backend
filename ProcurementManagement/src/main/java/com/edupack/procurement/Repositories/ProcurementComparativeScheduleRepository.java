package com.edupack.procurement.Repositories;

import com.edupack.commons.jpa.BaseDao;
import com.edupack.procurement.Model.ProcurementComparativeSchedule;

import java.util.List;
import java.util.Optional;

public interface ProcurementComparativeScheduleRepository extends BaseDao<ProcurementComparativeSchedule> {

    List<ProcurementComparativeSchedule> findByHeaderIdOrderByIdAsc(Long rfqId);

    List<ProcurementComparativeSchedule> findByRfqLineIdOrderByAmountQuotedAsc(Long rfqLineId);

    List<ProcurementComparativeSchedule> findBySupplierIdOrderByIdDesc(Long supplierId);

    boolean existsByRfqLineIdAndSupplierId(Long rfqLineId, Long supplierId);

    Optional<ProcurementComparativeSchedule> findFirstByRfqLineIdAndSupplierId(Long rfqLineId, Long supplierId);
}
