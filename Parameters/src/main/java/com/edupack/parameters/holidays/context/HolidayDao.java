package com.edupack.parameters.holidays.context;

import com.edupack.commons.jpa.BaseDao;

import java.time.LocalDate;
import java.util.Date;

/**
 * @author Knowledge Kwaramba
 * @created 24/09/2022 - 08:54
 * @project edupack-gateway
 */
interface HolidayDao extends BaseDao<Holiday> {

    boolean existsByDate(LocalDate date);

}
