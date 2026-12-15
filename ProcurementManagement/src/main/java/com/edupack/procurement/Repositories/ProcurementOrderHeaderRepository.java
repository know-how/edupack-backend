package com.edupack.procurement.Repositories;

import com.edupack.commons.jpa.BaseDao;
import com.edupack.procurement.Model.ProcurementOrderHeader;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;

public interface ProcurementOrderHeaderRepository extends BaseDao<ProcurementOrderHeader> {

    Page<ProcurementOrderHeader> findByDeletedFalse(Pageable pageable);

    Page<ProcurementOrderHeader> findByStatusAndDeletedFalse(String status, Pageable pageable);

    Optional<ProcurementOrderHeader> findByOrderNumber(String orderNumber);

    boolean existsByOrderNumber(String orderNumber);

    long countByOrderNumberStartingWith(String prefix);

    long countByStatus(String status);

    List<ProcurementOrderHeader> findBySupplierIdOrderByIdDesc(Long supplierId);

    @Query("select o.status, count(o) from ProcurementOrderHeader o where o.deleted = false group by o.status")
    List<Object[]> countGroupedByStatus();
}
