package com.edupack.curriculummanagement.Repositories;

import com.edupack.commons.jpa.BaseDao;
import com.edupack.curriculummanagement.Models.CurriculumCourse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * @Author : Knowleldge Kwaramba
 * @Project : edupack-backend
 * @Package : com.edupack.curriculummanagement.Repositories
 * @DATE : 01/18/2025
 */

@Repository
public interface CurriculumCourseRepository extends BaseDao<CurriculumCourse> {
    boolean existsByTitle(String title);
    boolean existsByTitleAndIdIsNot(String title, Long id);

    @Query("select c from CurriculumCourse c where c.deleted = false and (" +
            "lower(c.title) like lower(concat('%', :q, '%')) or " +
            "lower(c.code) like lower(concat('%', :q, '%')) or " +
            "lower(c.description) like lower(concat('%', :q, '%')))")
    Page<CurriculumCourse> search(@Param("q") String query, Pageable pageable);

    List<CurriculumCourse> findAllByCurriculumProgram_IdAndDeletedIsFalseOrderByCodeAsc(Long programId);
}
