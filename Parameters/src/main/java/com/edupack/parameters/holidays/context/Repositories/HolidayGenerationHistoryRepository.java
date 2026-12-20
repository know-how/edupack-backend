package com.edupack.parameters.holidays.context.Repositories;

import com.edupack.commons.jpa.BaseDao;
import com.edupack.parameters.holidays.context.Models.HolidayGenerationHistory;

import java.util.List;

public interface HolidayGenerationHistoryRepository extends BaseDao<HolidayGenerationHistory> {
    List<HolidayGenerationHistory> findByDeletedFalseOrderByGeneratedAtDescIdDesc();
    List<HolidayGenerationHistory> findByCountryCodeAndDeletedFalseOrderByHolidayYearDescGeneratedAtDesc(String countryCode);
}
