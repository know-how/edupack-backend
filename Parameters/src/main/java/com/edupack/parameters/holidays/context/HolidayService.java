package com.edupack.parameters.holidays.context;

import java.time.LocalDate;
import java.util.Date;
import java.util.Collection;

/**
 * @author Knowledge Kwaramba
 * @created 24/09/2022 - 08:54
 * @project edupack-gateway
 */
public interface HolidayService {

    Holiday add(LocalDate localDate);

    void delete(long id);

    Collection<Holiday> findAll();

}
