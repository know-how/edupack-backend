package com.edupack.curriculummanagement.Repositories;

import com.edupack.commons.jpa.BaseDao;
import com.edupack.curriculummanagement.Models.CurriculumGradingCriteria;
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
public interface CurriculumGradingCriteriaRepository extends BaseDao<CurriculumGradingCriteria>
{
    boolean existsByTitle(String name);
    boolean existsByTitleAndIdIsNot(String name, Long id);

    @Query("select g from CurriculumGradingCriteria g where g.deleted = false and (" +
            "lower(g.title) like lower(concat('%', :q, '%')) or " +
            "lower(g.description) like lower(concat('%', :q, '%')))")
    Page<CurriculumGradingCriteria> search(@Param("q") String query, Pageable pageable);
}
