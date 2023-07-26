package com.edupack.admission.Repositories;

import com.edupack.admission.Models.AdmissionAcademicYear;
import com.edupack.commons.jpa.BaseDao;
import org.springframework.stereotype.Repository;

import java.util.Date;

/**
 * @author knowhow
 * @Project IntelliJ IDEA
 * @Package com.edupack.admission.com.edupack.settings.com.edupac.Repositories
 * @Date 12/11/2022
 */
@Repository
public interface AdmissionAcademicYearRepository extends BaseDao<AdmissionAcademicYear> {
    boolean yearAndSemester(Date academic_year, long semester);
}