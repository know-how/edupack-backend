package com.edupack.curriculummanagement.Repositories;

import com.edupack.commons.jpa.BaseDao;
import com.edupack.curriculummanagement.Models.CurriculumClass;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface CurriculumClassRepository extends BaseDao<CurriculumClass> {

    @Query("select c from CurriculumClass c where c.deleted = false and " +
            "lower(c.name) like lower(concat('%', :q, '%'))")
    Page<CurriculumClass> search(@Param("q") String query, Pageable pageable);

    List<CurriculumClass> findAllByDeletedIsFalseOrderByNameAsc();
}
