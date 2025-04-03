package com.edupack.parameters.holidays.context;

import com.edupack.commons.exceptions.InvalidRequestException;
import lombok.val;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.Date;
import java.util.Collection;
import java.util.Comparator;
import java.util.stream.Collectors;

/**
 * @author Knowledge Kwaramba
 * @created 24/09/2022 - 08:54
 * @project edupack-gateway
 */

@Service
class HolidayServiceImpl implements HolidayService {

    private final HolidayDao holidayDao;

    HolidayServiceImpl(HolidayDao holidayDao) {
        this.holidayDao = holidayDao;
    }

    @Override
    public Holiday add(LocalDate localDate) {

        val exists = holidayDao.existsByDate(localDate);

        if (exists) {
            throw new InvalidRequestException("Holiday date already present in the system");
        }

        return holidayDao.save(new Holiday(localDate));
    }

    @Override
    public void delete(long id) {
        holidayDao.deleteById(id);
    }

    @Override
    public Collection<Holiday> findAll() {
        return holidayDao.findAll()
                .stream()
                .sorted(Comparator.comparing(Holiday::getDate))
                .collect(Collectors.toList());
    }
}
