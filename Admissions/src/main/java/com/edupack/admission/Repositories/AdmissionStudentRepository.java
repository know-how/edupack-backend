package com.edupack.admission.Repositories;

import com.edupack.admission.Models.AdmissionStudent;
import com.edupack.commons.jpa.BaseDao;
import org.springframework.stereotype.Repository;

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
}
