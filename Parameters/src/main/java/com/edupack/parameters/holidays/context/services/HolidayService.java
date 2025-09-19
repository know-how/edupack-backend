package com.edupack.parameters.holidays.context.services;

import com.edupack.commons.service.DomainService;
import com.edupack.parameters.holidays.context.Models.Holiday;
import com.edupack.parameters.holidays.context.services.commands.CreateHoliday;

import java.time.LocalDate;
import java.util.Collection;

/**
 * @author Knowledge Kwaramba
 * @created 24/09/2022 - 08:54
 * @project edupack-gateway
 */
public interface HolidayService extends DomainService<Holiday, CreateHoliday,CreateHoliday> {

//    Holiday add(LocalDate localDate);
//
//    void delete(long id);
//
//    Collection<Holiday> findAll();

    Collection<Holiday> findByYear(int year);
}
