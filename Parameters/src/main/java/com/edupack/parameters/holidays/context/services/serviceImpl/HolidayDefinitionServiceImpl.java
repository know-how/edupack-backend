package com.edupack.parameters.holidays.context.services.serviceImpl;

import com.edupack.commons.exceptions.InvalidRequestException;
import com.edupack.commons.service.DomainServiceImpl;
import com.edupack.parameters.country.context.Country;
import com.edupack.parameters.country.context.CountryDao;
import com.edupack.parameters.holidays.context.Models.HolidayDefinition;
import com.edupack.parameters.holidays.context.Models.HolidayType;
import com.edupack.parameters.holidays.context.Repositories.HolidayDefinitionRepository;
import com.edupack.parameters.holidays.context.Repositories.HolidayTypeRepository;
import com.edupack.parameters.holidays.context.services.HolidayDefinitionService;
import com.edupack.parameters.holidays.context.services.commands.CreateHolidayDefinition;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class HolidayDefinitionServiceImpl extends DomainServiceImpl<HolidayDefinition, CreateHolidayDefinition, CreateHolidayDefinition> implements HolidayDefinitionService {
    private final HolidayDefinitionRepository holidayDefinitionRepository;
    private final CountryDao countryDao;
    private final HolidayTypeRepository holidayTypeRepository;

    public HolidayDefinitionServiceImpl(HolidayDefinitionRepository holidayDefinitionRepository,
                                        CountryDao countryDao,
                                        HolidayTypeRepository holidayTypeRepository) {
        super(holidayDefinitionRepository);
        this.holidayDefinitionRepository = holidayDefinitionRepository;
        this.countryDao = countryDao;
        this.holidayTypeRepository = holidayTypeRepository;
    }

    @Override
    protected Class<HolidayDefinition> getEntityClass() {
        return HolidayDefinition.class;
    }

    @Override
    @Transactional
    public HolidayDefinition create(CreateHolidayDefinition command) {
        Country country = resolveCountry(command, null);
        HolidayType holidayType = resolveHolidayType(command, null);
        command.setCountryCode(country.getCode());
        if (birthdayDuplicate(command.getName(), country.getCode(), null)) {
            throw new IllegalArgumentException("Holiday definition with name " + command.getName()
                    + " already exists for country " + country.getCode());
        }
        HolidayDefinition holidayDefinition = new HolidayDefinition();
        holidayDefinition.update(command);
        holidayDefinition.setCountry(country);
        holidayDefinition.setHolidayType(holidayType);
        holidayDefinition.setDeleted(false);
        holidayDefinition.setActive(true);
        return holidayDefinitionRepository.save(holidayDefinition);
    }

    @Override
    @Transactional
    public HolidayDefinition update(CreateHolidayDefinition command) {
        HolidayDefinition holidayDefinition = findById(command.getId());
        Country country = resolveCountry(command, holidayDefinition.getCountry());
        HolidayType holidayType = resolveHolidayType(command, holidayDefinition.getHolidayType());
        command.setCountryCode(country.getCode());
        if (birthdayDuplicate(command.getName(), country.getCode(), holidayDefinition.getId())) {
            throw new IllegalArgumentException("Holiday definition with name " + command.getName()
                    + " already exists for country " + country.getCode());
        }
        holidayDefinition.update(command);
        holidayDefinition.setCountry(country);
        holidayDefinition.setHolidayType(holidayType);
        return holidayDefinitionRepository.save(holidayDefinition);
    }

    private boolean birthdayDuplicate(String name, String countryCode, Long excludeId) {
        if (excludeId == null) {
            return holidayDefinitionRepository.existsByNameIgnoreCaseAndCountry_CodeAndDeletedFalse(name, countryCode);
        }
        return holidayDefinitionRepository.existsByNameIgnoreCaseAndCountry_CodeAndDeletedFalseAndIdIsNot(
                name, countryCode, excludeId);
    }

    private Country resolveCountry(CreateHolidayDefinition command, Country current) {
        if (command.getCountryId() != null) {
            return countryDao.findById(command.getCountryId())
                    .filter(c -> !c.isDeleted())
                    .orElseThrow(() -> new InvalidRequestException("Country not found: " + command.getCountryId()));
        }
        String code = command.getCountryCode();
        if ((code == null || code.isBlank()) && current != null) {
            return current;
        }
        if (code == null || code.isBlank()) code = "ZW";
        String normalized = code.trim().toUpperCase();
        return countryDao.findAll().stream()
                .filter(c -> !c.isDeleted() && normalized.equalsIgnoreCase(c.getCode()))
                .findFirst()
                .orElseThrow(() -> new InvalidRequestException("Country with ISO code " + normalized + " is not configured in Parameters > Country"));
    }

    private HolidayType resolveHolidayType(CreateHolidayDefinition command, HolidayType current) {
        if (command.getHolidayTypeId() != null) {
            return holidayTypeRepository.findById(command.getHolidayTypeId())
                    .filter(t -> !t.isDeleted())
                    .orElseThrow(() -> new InvalidRequestException("Holiday type not found: " + command.getHolidayTypeId()));
        }
        String raw = command.getHolidayType();
        if ((raw == null || raw.isBlank()) && current != null) {
            return current;
        }
        String canonical = HolidayType.canonicalName(raw);
        return holidayTypeRepository.findByNameIgnoreCaseAndDeletedFalse(canonical)
                .orElseThrow(() -> new InvalidRequestException(
                        "Holiday type '" + canonical + "' is not configured in Parameters > Holidays > Holiday Types"));
    }
}
