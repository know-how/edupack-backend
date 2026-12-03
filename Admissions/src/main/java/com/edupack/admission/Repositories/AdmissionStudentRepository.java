package com.edupack.admission.Repositories;

import com.edupack.admission.Models.AdmissionStudent;
import com.edupack.admission.Models.Enums.ApplictionProgress;
import com.edupack.commons.jpa.BaseDao;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Collection;
import java.util.List;

/**
 * @author knowhow
 * @Project IntelliJ IDEA
 * @Package com.edupack.hr.com.edupack.settings.com.edupac.Repositories
 * @Date 9/11/2022
 */
@Repository
public interface AdmissionStudentRepository extends BaseDao<AdmissionStudent> {

//    Optional<AdmissionStudent> findByEmail(String email);
//
//    Optional<AdmissionStudent> findByContact(String contact);
//    List<AdmissionStudent> findByNationalId(String nationalId);

    boolean existsByEmailOrNationalId(String email,String nationalId);

    @Query("select count(s) from AdmissionStudent s where s.deleted = false")
    long countActive();

    @Query("select count(s) from AdmissionStudent s where s.deleted = false and s.applicationStatus in :statuses")
    long countActiveByStatusIn(@Param("statuses") Collection<ApplictionProgress> statuses);

    @Query("select s.applicationStatus, count(s) from AdmissionStudent s " +
            "where s.deleted = false and s.applicationStatus is not null " +
            "group by s.applicationStatus")
    List<Object[]> countGroupedByStatus();
}
