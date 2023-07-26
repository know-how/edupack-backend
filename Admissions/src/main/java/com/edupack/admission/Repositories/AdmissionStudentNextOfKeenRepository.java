package com.edupack.admission.Repositories;

import com.edupack.admission.Models.AdmissionStudentNextOfKeen;
import com.edupack.commons.jpa.BaseDao;
import org.springframework.stereotype.Repository;

/**
 * @author knowhow
 * @Project IntelliJ IDEA
 * @Package com.edupack.admission.com.edupack.settings.com.edupac.Repositories
 * @Date 12/11/2022
 */
@Repository
public interface AdmissionStudentNextOfKeenRepository extends BaseDao<AdmissionStudentNextOfKeen> {
    /* Created by knowhow on 12/11/2022 */
    boolean existsByStudentAndFullname(long student,String fullname);
    boolean existsById(long id);
}
 