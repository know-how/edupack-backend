package com.edupack.curriculummanagement.Repositories;

import com.edupack.commons.jpa.BaseDao;
import com.edupack.curriculummanagement.Models.CurriculumOutcome;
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
public interface CurriculumOutcomeRepository extends BaseDao<CurriculumOutcome> {
    boolean existsByTitle(String title);
    boolean existsByTitleAndIdIsNot(String title, Long id);

    @Query("select o from CurriculumOutcome o where o.deleted = false and (" +
            "lower(o.title) like lower(concat('%', :q, '%')) or " +
            "lower(o.level) like lower(concat('%', :q, '%')) or " +
            "lower(o.assessmentMethod) like lower(concat('%', :q, '%')) or " +
            "lower(o.description) like lower(concat('%', :q, '%')))")
    Page<CurriculumOutcome> search(@Param("q") String query, Pageable pageable);
}
