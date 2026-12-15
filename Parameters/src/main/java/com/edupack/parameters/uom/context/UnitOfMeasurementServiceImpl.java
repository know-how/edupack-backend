package com.edupack.parameters.uom.context;

import com.edupack.commons.exceptions.InvalidRequestException;
import com.edupack.commons.service.DomainServiceImpl;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Locale;

@Service
public class UnitOfMeasurementServiceImpl
        extends DomainServiceImpl<UnitOfMeasurement, CreateUnitOfMeasurementCommand, UpdateUnitOfMeasurementCommand>
        implements UnitOfMeasurementService {

    private final UnitOfMeasurementDao unitOfMeasurementDao;

    public UnitOfMeasurementServiceImpl(UnitOfMeasurementDao unitOfMeasurementDao) {
        super(unitOfMeasurementDao);
        this.unitOfMeasurementDao = unitOfMeasurementDao;
    }

    @Override
    @Transactional
    public UnitOfMeasurement create(CreateUnitOfMeasurementCommand command) {
        if (command == null) {
            throw new InvalidRequestException("Unit of measurement payload is required");
        }
        String name = requireText(command.getName(), "Unit name");
        String code = requireText(command.getCode(), "Unit code").toUpperCase(Locale.ROOT);

        if (unitOfMeasurementDao.existsByNameIgnoreCaseAndDeletedFalse(name)) {
            throw new InvalidRequestException("Unit of measurement with name '" + name + "' already exists");
        }
        if (unitOfMeasurementDao.existsByCodeIgnoreCaseAndDeletedFalse(code)) {
            throw new InvalidRequestException("Unit of measurement with code '" + code + "' already exists");
        }

        command.setName(name);
        command.setCode(code);
        return repository.save(UnitOfMeasurement.fromCommand(command));
    }

    @Override
    @Transactional
    public UnitOfMeasurement update(UpdateUnitOfMeasurementCommand command) {
        if (command == null) {
            throw new InvalidRequestException("Unit of measurement payload is required");
        }
        UnitOfMeasurement unit = findById(command.getId());
        String name = requireText(command.getName(), "Unit name");
        String code = requireText(command.getCode(), "Unit code").toUpperCase(Locale.ROOT);

        unitOfMeasurementDao.findByNameIgnoreCaseAndDeletedFalse(name)
                .filter(existing -> !existing.getId().equals(unit.getId()))
                .ifPresent(existing -> {
                    throw new InvalidRequestException("Unit name is already used by another unit of measurement");
                });
        unitOfMeasurementDao.findByCodeIgnoreCaseAndDeletedFalse(code)
                .filter(existing -> !existing.getId().equals(unit.getId()))
                .ifPresent(existing -> {
                    throw new InvalidRequestException("Unit code is already used by another unit of measurement");
                });

        command.setName(name);
        command.setCode(code);
        unit.update(command);
        return repository.save(unit);
    }

    @Override
    @Transactional(readOnly = true)
    public List<UnitOfMeasurement> findAllActive() {
        return unitOfMeasurementDao.findByDeletedFalseAndActiveTrueOrderByNameAsc();
    }

    @Override
    @Transactional(readOnly = true)
    public List<UnitOfMeasurement> findAllAvailable() {
        return unitOfMeasurementDao.findByDeletedFalseOrderByNameAsc();
    }

    @Override
    protected Class<UnitOfMeasurement> getEntityClass() {
        return UnitOfMeasurement.class;
    }

    private String requireText(String value, String field) {
        if (value == null || value.trim().isEmpty()) {
            throw new InvalidRequestException(field + " is required");
        }
        return value.trim();
    }
}
