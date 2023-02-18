package com.edupack.admission.Repositories;

import com.edupack.admission.Models.AdmissionProgram;
import com.edupack.commons.jpa.BaseDao;
import org.springframework.stereotype.Repository;

import java.util.Optional;

/**
 * @author knowhow
 * @Project IntelliJ IDEA
 * @Package com.edupack.hr.com.edupack.settings.Repositories
 * @Date 9/11/2022
 */
@Repository
public interface AdmissionProgramRepository extends BaseDao<AdmissionProgram> {
//    Optional<AdmissionProgram> findById(long id);
    Optional<AdmissionProgram> findByCode(String code);

    boolean existsByNameOrCode(String name,String code);

    boolean existsByNameAndIdIsNot(String name, long id);
}
