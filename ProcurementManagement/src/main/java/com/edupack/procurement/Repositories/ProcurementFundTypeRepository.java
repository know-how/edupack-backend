package com.edupack.procurement.Repositories;

import com.edupack.commons.jpa.BaseDao;
import com.edupack.procurement.Model.ProcurementFundType;

import java.util.List;
import java.util.Optional;

public interface ProcurementFundTypeRepository extends BaseDao<ProcurementFundType> {

    List<ProcurementFundType> findByDeletedFalseOrderByDescriptionAsc();

    Optional<ProcurementFundType> findByDescriptionIgnoreCaseAndDeletedFalse(String description);

    boolean existsByDescriptionIgnoreCaseAndDeletedFalse(String description);
}
