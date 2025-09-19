package com.edupack.parameters.holidays.context.services.serviceImpl;

import com.edupack.commons.exceptions.InvalidRequestException;
import com.edupack.commons.service.DomainServiceImpl;
import com.edupack.parameters.holidays.context.Models.Holiday;
import com.edupack.parameters.holidays.context.Models.HolidayDefinition;
import com.edupack.parameters.holidays.context.Repositories.HolidayDefinitionRepository;
import com.edupack.parameters.holidays.context.Repositories.HolidayRepository;
import com.edupack.parameters.holidays.context.services.HolidayService;
import com.edupack.parameters.holidays.context.services.commands.CreateHoliday;
import lombok.val;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.Collection;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

/**
 * @author Knowledge Kwaramba
 * @created 24/09/2022 - 08:54
 * @project edupack-gateway
 */

@Service
class HolidayServiceImpl extends DomainServiceImpl<Holiday, CreateHoliday,CreateHoliday> implements HolidayService {

    private final HolidayRepository holidayDao;
    private final HolidayDefinitionRepository holidayDefinitionRepository;

    HolidayServiceImpl(HolidayRepository holidayDao, HolidayDefinitionRepository holidayDefinitionRepository) {
        super(holidayDao);
        this.holidayDao = holidayDao;
        this.holidayDefinitionRepository = holidayDefinitionRepository;
    }

    @Override
    public Holiday create(CreateHoliday createHoliday) {
        try {
            val exists = holidayDao.existsByDate(createHoliday.getDate());

            if (exists) {
                throw new InvalidRequestException("Holiday date already present in the system");
            }

            HolidayDefinition holidayDefinition = holidayDefinitionRepository.findById(createHoliday.getDefinition())
                    .orElseThrow(()-> new InvalidRequestException("Holiday definition not found"));

            Holiday holiday = Holiday.fromCommand(createHoliday);
            holiday.setDefinition(holidayDefinition);
            return holidayDao.save(holiday);
        } catch (RuntimeException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public Holiday update(CreateHoliday createHoliday) {
        try {
            val exists = holidayDao.existsByDate(createHoliday.getDate());
//
            if (exists) {
                throw new InvalidRequestException("Holiday date already present in the system");
            }

            HolidayDefinition holidayDefinition = holidayDefinitionRepository.findById(createHoliday.getDefinition())
                    .orElseThrow(()-> new InvalidRequestException("Holiday definition not found"));

            Holiday holiday =findById(createHoliday.getId());
            holiday.setDefinition(holidayDefinition);
            holiday.update(createHoliday);
            return holidayDao.save(holiday);
        } catch (RuntimeException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public Collection<Holiday> findAll() {
        return holidayDao.findAll()
                .stream()
                .sorted(Comparator.comparing(Holiday::getDate))
                .collect(Collectors.toList());
    }

    @Override
    protected Class<Holiday> getEntityClass() {
        return null;
    }

    @Override
    public Collection<Holiday> findByYear(int year) {
        return holidayDao.findByYear(year);
    }
}
