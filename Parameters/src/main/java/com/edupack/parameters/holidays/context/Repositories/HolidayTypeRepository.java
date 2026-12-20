package com.edupack.parameters.holidays.context.Repositories;

import com.edupack.commons.jpa.BaseDao;
import com.edupack.parameters.holidays.context.Models.HolidayType;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface HolidayTypeRepository extends BaseDao<HolidayType> {
    Optional<HolidayType> findByNameIgnoreCaseAndDeletedFalse(String name);
    boolean existsByNameIgnoreCaseAndDeletedFalse(String name);
    boolean existsByNameIgnoreCaseAndDeletedFalseAndIdIsNot(String name, Long id);
    List<HolidayType> findByDeletedFalseOrderByNameAsc();
}
