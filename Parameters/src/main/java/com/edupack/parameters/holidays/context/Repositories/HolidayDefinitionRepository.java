package com.edupack.parameters.holidays.context.Repositories;

import com.edupack.commons.jpa.BaseDao;
import com.edupack.parameters.holidays.context.Models.HolidayDefinition;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface HolidayDefinitionRepository extends BaseDao<HolidayDefinition> {
    boolean existsByName(String name);
    boolean existsByNameAndIdIsNot(String name, Long id);
    boolean existsByNameIgnoreCaseAndCountry_CodeAndDeletedFalse(String name, String countryCode);
    boolean existsByNameIgnoreCaseAndCountry_CodeAndDeletedFalseAndIdIsNot(String name, String countryCode, Long id);
    List<HolidayDefinition> findByIsRecurringTrueAndCountry_Code(String countryCode);
    List<HolidayDefinition> findByCountry_CodeAndDeletedFalseOrderByRecurrenceMonthAscRecurrenceDayOfMonthAsc(String countryCode);
    List<HolidayDefinition> findByDeletedFalseOrderByNameAsc();
}
