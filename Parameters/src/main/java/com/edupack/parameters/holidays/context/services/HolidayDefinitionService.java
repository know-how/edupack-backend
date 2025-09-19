package com.edupack.parameters.holidays.context.services;

import com.edupack.commons.service.DomainService;
import com.edupack.parameters.holidays.context.Models.HolidayDefinition;
import com.edupack.parameters.holidays.context.services.commands.CreateHolidayDefinition;

/**
 * @Author : Knowleldge Kwaramba
 * @Project : edupack-backend
 * @Package : com.edupack.parameters.holidays.context.services
 * @DATE : 09/18/2025-12:27
 */
public interface HolidayDefinitionService extends DomainService<HolidayDefinition, CreateHolidayDefinition, CreateHolidayDefinition> {
}
