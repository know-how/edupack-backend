package com.edupack.parameters.holidays.context.Repositories;

import com.edupack.commons.jpa.BaseDao;
import com.edupack.parameters.holidays.context.Models.HolidayDefinition;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * @Author : Knowleldge Kwaramba
 * @Project : edupack-backend
 * @Package : com.edupack.parameters.holidays.context.Repositories
 * @DATE : 09/18/2025-11:15
 */
@Repository
public interface HolidayDefinitionRepository extends BaseDao<HolidayDefinition> {

    boolean existsByName(String name);
    boolean existsByNameAndIdIsNot(String name, Long id);
    /**
     * Finds all recurring holiday definitions for a specific country.
     * @param countryCode The 2-letter ISO country code.
     * @return A list of recurring holiday definitions.
     */
    List<HolidayDefinition> findByIsRecurringTrueAndCountryCode(String countryCode);
}
