package com.edupack.curriculummanagement.Repositories;

import com.edupack.commons.jpa.BaseDao;
import com.edupack.curriculummanagement.Models.CurriculumCourseSection;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

/**
 * @Author : Knowleldge Kwaramba
 * @Project : edupack-backend
 * @Package : com.edupack.curriculummanagement.Repositories
 * @DATE : 01/18/2025
 */
@Repository
public interface CurriculumCoursesSectionRepository extends BaseDao<CurriculumCourseSection> {
    boolean existsByTitle(String title);
    boolean existsByTitleAndIdIsNot(String title, Long id);

    @Query("select s from CurriculumCourseSection s where s.deleted = false and (" +
            "lower(s.title) like lower(concat('%', :q, '%')) or " +
            "lower(s.code) like lower(concat('%', :q, '%')))")
    Page<CurriculumCourseSection> search(@Param("q") String query, Pageable pageable);
}
