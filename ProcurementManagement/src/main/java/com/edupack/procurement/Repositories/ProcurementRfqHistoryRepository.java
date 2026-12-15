package com.edupack.procurement.Repositories;

import com.edupack.commons.jpa.BaseDao;
import com.edupack.procurement.Model.ProcurementRfqHistory;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ProcurementRfqHistoryRepository extends BaseDao<ProcurementRfqHistory> {

    List<ProcurementRfqHistory> findByRfqIdOrderByIdAsc(Long rfqId);
}
