package com.edupack.procurement.Repositories;

import com.edupack.commons.jpa.BaseDao;
import com.edupack.procurement.Model.ProcurementConfiguration;

import java.util.Optional;

public interface ProcurementConfigurationRepository extends BaseDao<ProcurementConfiguration> {

    Optional<ProcurementConfiguration> findTopByOrderByIdAsc();
}
