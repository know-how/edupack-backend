package com.edupack.parameters.holidays.context.services.serviceImpl;

import com.edupack.commons.service.DomainServiceImpl;
import com.edupack.parameters.holidays.context.Models.HolidayDefinition;
import com.edupack.parameters.holidays.context.Repositories.HolidayDefinitionRepository;
import com.edupack.parameters.holidays.context.services.HolidayDefinitionService;
import com.edupack.parameters.holidays.context.services.commands.CreateHolidayDefinition;
import org.springframework.stereotype.Service;

/**
 * @Author : Knowleldge Kwaramba
 * @Project : edupack-backend
 * @Package : com.edupack.parameters.holidays.context.services.serviceImpl
 * @DATE : 09/18/2025-12:31
 */
@Service
public class HolidayDefinitionServiceImpl extends DomainServiceImpl<HolidayDefinition, CreateHolidayDefinition, CreateHolidayDefinition> implements HolidayDefinitionService {
    private final HolidayDefinitionRepository holidayDefinitionRepository;

    public HolidayDefinitionServiceImpl(HolidayDefinitionRepository holidayDefinitionRepository) {
        super(holidayDefinitionRepository);
        this.holidayDefinitionRepository = holidayDefinitionRepository;
    }


    @Override
    protected Class<HolidayDefinition> getEntityClass() {
        return null;
    }

    @Override
    public HolidayDefinition create(CreateHolidayDefinition createHolidayDefinition) {
        try{
            if (holidayDefinitionRepository.existsByName(createHolidayDefinition.getName())) {
                throw new IllegalArgumentException("Holiday definition with name " + createHolidayDefinition.getName() + " already exists");
            }
            HolidayDefinition holidayDefinition = HolidayDefinition.fromCommand(createHolidayDefinition);

            return holidayDefinitionRepository.save(holidayDefinition);

        } catch (RuntimeException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public HolidayDefinition update(CreateHolidayDefinition createHolidayDefinition) {
        try{
            if (holidayDefinitionRepository.existsByName(createHolidayDefinition.getName())) {
                throw new IllegalArgumentException("Holiday definition with name " + createHolidayDefinition.getName() + " already exists");
            }
            HolidayDefinition holidayDefinition = findById(createHolidayDefinition.getId());
            holidayDefinition.update(createHolidayDefinition);
            return holidayDefinitionRepository.save(holidayDefinition);

        } catch (RuntimeException e) {
            throw new RuntimeException(e);
        }
    }
}
