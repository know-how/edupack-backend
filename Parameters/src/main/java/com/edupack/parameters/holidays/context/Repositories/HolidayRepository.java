package com.edupack.parameters.holidays.context.Repositories;

import com.edupack.commons.jpa.BaseDao;
import com.edupack.parameters.holidays.context.Models.Holiday;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.Collection;
import java.util.Set;

public interface HolidayRepository extends BaseDao<Holiday> {

    boolean existsByDate(LocalDate date);

    boolean existsByDateAndCountryCode(LocalDate date, String countryCode);
    boolean existsByDateAndCountryCodeAndIdIsNot(LocalDate date, String countryCode, Long id);

    @Query("SELECT h.date FROM Holiday h WHERE YEAR(h.date) = :year")
    Set<LocalDate> findHolidayDatesByYear(int year);

    @Query("SELECT h.date FROM Holiday h WHERE YEAR(h.date) = :year AND h.countryCode = :countryCode")
    Set<LocalDate> findHolidayDatesByYearAndCountryCode(int year, String countryCode);

    @Query("SELECT h FROM Holiday h WHERE YEAR(h.date) = :year")
    Collection<Holiday> findByYear(@Param("year") int year);

    @Query("SELECT h FROM Holiday h WHERE YEAR(h.date) = :year AND h.countryCode = :countryCode ORDER BY h.date")
    Collection<Holiday> findByYearAndCountryCode(@Param("year") int year, @Param("countryCode") String countryCode);

    Collection<Holiday> findByCountryCodeOrderByDateAsc(String countryCode);
}
