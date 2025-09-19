package com.edupack.parameters.holidays.context.Repositories;

import com.edupack.commons.jpa.BaseDao;
import com.edupack.parameters.holidays.context.Models.Holiday;
import feign.Param;
import org.springframework.data.jpa.repository.Query;

import java.time.LocalDate;
import java.util.Collection;
import java.util.Set;

/**
 * @author Knowledge Kwaramba
 * @created 24/09/2022 - 08:54
 * @project edupack-gateway
 */
public interface HolidayRepository extends BaseDao<Holiday> {

    boolean existsByDate(LocalDate date);

    /**
     * Finds all holiday dates for a given year to allow for efficient checking of existing holidays.
     * @param year The target year.
     * @return A set of all holiday dates in that year.
     */
    @Query("SELECT h.date FROM Holiday h WHERE YEAR(h.date) = :year")
    Set<LocalDate> findHolidayDatesByYear(int year);

    /**
     * Finds all Holiday entities for a given year.
     * @param year The year to search for.
     * @return A collection of all holidays in that year.
     */
    @Query("SELECT h FROM Holiday h WHERE YEAR(h.date) = :year")
    Collection<Holiday> findByYear(@Param("year") int year);
}
