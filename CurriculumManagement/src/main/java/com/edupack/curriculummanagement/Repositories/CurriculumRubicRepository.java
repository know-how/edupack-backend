package com.edupack.curriculummanagement.Repositories;

import com.edupack.commons.jpa.BaseDao;
import com.edupack.curriculummanagement.Models.CurriculumRubic;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

/**
 * @Author : Knowleldge Kwaramba
 * @Project : edupack-backend
 * @Package : com.edupack.curriculummanagement.Repositories
 * @DATE : 01/19/2025
 */
@Repository
public interface CurriculumRubicRepository extends BaseDao<CurriculumRubic> {
    boolean existsByTitle(String title);
    boolean existsByTitleAndIdIsNot(String title, Long id);

    @Query("select r from CurriculumRubic r where r.deleted = false and (" +
            "lower(r.title) like lower(concat('%', :q, '%')) or " +
            "lower(r.description) like lower(concat('%', :q, '%')))")
    Page<CurriculumRubic> search(@Param("q") String query, Pageable pageable);
}
