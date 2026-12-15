package com.edupack.curriculummanagement.Repositories;

import com.edupack.commons.jpa.BaseDao;
import com.edupack.curriculummanagement.Models.CurriculumCourseResource;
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
public interface CurriculumCourseResourceRepository extends BaseDao<CurriculumCourseResource> {
    boolean existsByName(String name);
    boolean existsByNameAndIdIsNot(String name, Long id);

    @Query("select r from CurriculumCourseResource r where r.deleted = false and " +
            "lower(r.name) like lower(concat('%', :q, '%'))")
    Page<CurriculumCourseResource> search(@Param("q") String query, Pageable pageable);

    List<CurriculumCourseResource> findAllByCurriculumCourse_IdAndDeletedIsFalseOrderByNameAsc(Long courseId);
}
