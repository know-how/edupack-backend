package com.edupack.admission.Repositories;

import com.edupack.admission.Models.AdmissionSemester;
import com.edupack.commons.jpa.BaseDao;
import org.springframework.stereotype.Repository;

import java.util.Optional;

/**
 * @author knowhow
 * @Project IntelliJ IDEA
 * @Package com.edupack.admission.com.edupack.settings.com.edupac.Repositories
 * @Date 12/11/2022
 */
@Repository
public interface AdmissionSemesterRepository extends BaseDao<AdmissionSemester> {

    Optional<AdmissionSemester> findById(long id);
    boolean name(String name);

    boolean existsByNameAndIdIsNot(String name, long id);
}
