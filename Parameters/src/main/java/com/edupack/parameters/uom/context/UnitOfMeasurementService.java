package com.edupack.parameters.uom.context;

import com.edupack.commons.service.DomainService;

import java.util.List;

public interface UnitOfMeasurementService
        extends DomainService<UnitOfMeasurement, CreateUnitOfMeasurementCommand, UpdateUnitOfMeasurementCommand> {

    List<UnitOfMeasurement> findAllActive();

    List<UnitOfMeasurement> findAllAvailable();
}
