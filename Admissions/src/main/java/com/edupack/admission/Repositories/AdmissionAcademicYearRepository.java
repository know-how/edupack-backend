package com.edupack.admission.Repositories;

import com.edupack.admission.Models.AdmissionAcademicYear;
import com.edupack.commons.jpa.BaseDao;
import org.springframework.data.jpa.repository.Query;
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
//    @Query("SELECT CASE WHEN COUNT(ay) > 0 THEN true ELSE false END " +
//            "FROM AdmissionAcademicYear ay JOIN ay.semester s " +
//            "WHERE ay.year = :academic_year AND s.id = :semesterId")
//    boolean existsByYearAndSemesterId(Date academic_year, Long semesterId);
    boolean existsByYearAndSemester_Id(Date academic_year, Long semester);
}