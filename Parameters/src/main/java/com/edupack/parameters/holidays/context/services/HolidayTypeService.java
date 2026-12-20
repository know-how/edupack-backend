package com.edupack.parameters.holidays.context.services;

import com.edupack.commons.exceptions.InvalidRequestException;
import com.edupack.commons.exceptions.RecordNotFoundException;
import com.edupack.parameters.holidays.context.Models.HolidayType;
import com.edupack.parameters.holidays.context.Repositories.HolidayTypeRepository;
import com.edupack.parameters.holidays.context.services.commands.HolidayTypeCommand;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class HolidayTypeService {

    private final HolidayTypeRepository holidayTypeRepository;

    @Transactional(readOnly = true)
    public List<HolidayType> findAll() {
        return holidayTypeRepository.findByDeletedFalseOrderByNameAsc();
    }

    @Transactional(readOnly = true)
    public HolidayType findById(Long id) {
        return holidayTypeRepository.findById(id)
                .filter(type -> !type.isDeleted())
                .orElseThrow(() -> new RecordNotFoundException("Holiday type not found: " + id));
    }

    @Transactional
    public HolidayType create(HolidayTypeCommand command) {
        String name = normalizeName(command);
        if (holidayTypeRepository.existsByNameIgnoreCaseAndDeletedFalse(name)) {
            throw new InvalidRequestException("Holiday type with name " + name + " already exists");
        }
        HolidayType type = new HolidayType();
        type.setName(name);
        type.setDescription(normalizeDescription(command));
        type.setDeleted(false);
        type.setActive(true);
        return holidayTypeRepository.save(type);
    }

    @Transactional
    public HolidayType update(Long id, HolidayTypeCommand command) {
        HolidayType type = findById(id);
        String name = normalizeName(command);
        if (holidayTypeRepository.existsByNameIgnoreCaseAndDeletedFalseAndIdIsNot(name, id)) {
            throw new InvalidRequestException("Holiday type with name " + name + " already exists");
        }
        type.setName(name);
        type.setDescription(normalizeDescription(command));
        return holidayTypeRepository.save(type);
    }

    @Transactional
    public void delete(Long id) {
        HolidayType type = findById(id);
        type.setDeleted(true);
        type.setActive(false);
        holidayTypeRepository.save(type);
    }

    private String normalizeName(HolidayTypeCommand command) {
        if (command == null || command.getName() == null || command.getName().isBlank()) {
            throw new InvalidRequestException("Holiday type name is required");
        }
        return command.getName().trim().replaceAll("\\s+", " ");
    }

    private String normalizeDescription(HolidayTypeCommand command) {
        if (command == null || command.getDescription() == null) return null;
        String value = command.getDescription().trim();
        return value.isEmpty() ? null : value;
    }
}
