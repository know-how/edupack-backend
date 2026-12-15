package com.edupack.procurement.Repositories;

import com.edupack.commons.jpa.BaseDao;
import com.edupack.procurement.Model.ProcurementOrderHistory;

import java.util.List;

public interface ProcurementOrderHistoryRepository extends BaseDao<ProcurementOrderHistory> {

    List<ProcurementOrderHistory> findByHeaderIdOrderByCreatedDateDesc(Long orderId);
}
