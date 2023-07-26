package com.edupack.curriculummanagement.Repositories;

import com.edupack.commons.jpa.BaseDao;
import com.edupack.curriculummanagement.Models.CurriculumProgram;
import org.springframework.stereotype.Repository;

import java.util.Optional;

/**
 * @author knowhow
 * @Project IntelliJ IDEA
 * @Package com.edupack.hr.com.edupack.settings.com.edupac.Repositories
 * @Date 9/11/2022
 */
@Repository
public interface CurriculumProgramRepository extends BaseDao<CurriculumProgram> {
//    Optional<AdmissionProgram> findById(long id);
    Optional<CurriculumProgram> findByCode(String code);

    boolean existsByNameOrCode(String name,String code);

    boolean existsByNameAndIdIsNot(String name, long id);
}
