package com.edupack.procurement.Repositories;

import com.edupack.commons.jpa.BaseDao;
import com.edupack.procurement.Model.ProcurementItemUnit;

import java.util.List;
import java.util.Optional;

public interface ProcurementItemUnitRepository extends BaseDao<ProcurementItemUnit> {

    List<ProcurementItemUnit> findByDeletedFalseOrderByUnitAsc();

    Optional<ProcurementItemUnit> findByCodeIgnoreCaseAndDeletedFalse(String code);

    Optional<ProcurementItemUnit> findByUnitIgnoreCaseAndDeletedFalse(String unit);

    boolean existsByUnitIgnoreCaseAndDeletedFalse(String unit);
}
