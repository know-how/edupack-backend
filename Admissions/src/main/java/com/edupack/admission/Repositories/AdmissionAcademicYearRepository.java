package com.edupack.admission.Repositories;

import com.edupack.admission.Models.AdmissionAcademicYear;
import com.edupack.commons.jpa.BaseDao;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.Date;
import java.util.Date;

/**
 * @author knowhow
 * @Project IntelliJ IDEA
 * @Package com.edupack.admission.com.edupack.settings.com.edupac.Repositories
 * @Date 12/11/2022
 */
@Repository
public interface AdmissionAcademicYearRepository extends BaseDao<AdmissionAcademicYear> {
    boolean existsByYearAndSemester_Id(LocalDate academic_year, Long semester);
}