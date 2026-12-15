package com.edupack.parameters.uom.context;

import com.edupack.commons.jpa.BaseDao;

import java.util.List;
import java.util.Optional;

public interface UnitOfMeasurementDao extends BaseDao<UnitOfMeasurement> {

    boolean existsByNameIgnoreCaseAndDeletedFalse(String name);

    boolean existsByCodeIgnoreCaseAndDeletedFalse(String code);

    Optional<UnitOfMeasurement> findByNameIgnoreCaseAndDeletedFalse(String name);

    Optional<UnitOfMeasurement> findByCodeIgnoreCaseAndDeletedFalse(String code);

    List<UnitOfMeasurement> findByDeletedFalseOrderByNameAsc();

    List<UnitOfMeasurement> findByDeletedFalseAndActiveTrueOrderByNameAsc();
}
