package com.edupack.procurement.Repositories;

import com.edupack.commons.jpa.BaseDao;
import com.edupack.procurement.Model.ProcurementSupplier;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.Optional;

public interface ProcurementSupplierRepository extends BaseDao<ProcurementSupplier> {

    List<ProcurementSupplier> findByDeletedFalseOrderByNameAsc();

    List<ProcurementSupplier> findByStatusAndDeletedFalseOrderByNameAsc(String status);

    Page<ProcurementSupplier> findByDeletedFalse(Pageable pageable);

    Optional<ProcurementSupplier> findByNameIgnoreCaseAndDeletedFalse(String name);

    boolean existsByNameIgnoreCaseAndDeletedFalse(String name);

    long countByDeletedFalse();
}
