package com.edupack.procurement.Repositories;

import com.edupack.commons.jpa.BaseDao;
import com.edupack.procurement.Model.ProcurementOrderVariation;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;

public interface ProcurementOrderVariationRepository extends BaseDao<ProcurementOrderVariation> {

    Page<ProcurementOrderVariation> findByDeletedFalse(Pageable pageable);

    Page<ProcurementOrderVariation> findByStatusAndDeletedFalse(String status, Pageable pageable);

    List<ProcurementOrderVariation> findByHeaderIdOrderByIdDesc(Long orderId);

    long countByStatus(String status);
}
