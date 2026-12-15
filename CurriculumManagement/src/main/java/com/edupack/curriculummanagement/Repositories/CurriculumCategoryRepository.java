package com.edupack.curriculummanagement.Repositories;

import com.edupack.commons.jpa.BaseDao;
import com.edupack.curriculummanagement.Models.CurriculumCategory;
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
public interface CurriculumCategoryRepository extends BaseDao<CurriculumCategory> {
    boolean existsByCategory(String category);

    boolean existsByCategoryAndIdIsNot(String category, Long id);

    @Query("select c from CurriculumCategory c where c.deleted = false and (" +
            "lower(c.category) like lower(concat('%', :q, '%')) or " +
            "lower(c.description) like lower(concat('%', :q, '%')))")
    Page<CurriculumCategory> search(@Param("q") String query, Pageable pageable);
}
