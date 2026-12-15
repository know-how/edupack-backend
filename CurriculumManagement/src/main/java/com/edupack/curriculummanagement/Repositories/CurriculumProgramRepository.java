package com.edupack.curriculummanagement.Repositories;

import com.edupack.commons.jpa.BaseDao;
import com.edupack.curriculummanagement.Models.CurriculumProgram;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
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

    @Query("select p from CurriculumProgram p where p.deleted = false and (" +
            "lower(p.name) like lower(concat('%', :q, '%')) or " +
            "lower(p.code) like lower(concat('%', :q, '%')) or " +
            "lower(p.description) like lower(concat('%', :q, '%')))")
    Page<CurriculumProgram> search(@Param("q") String query, Pageable pageable);
}
