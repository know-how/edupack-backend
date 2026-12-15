package com.edupack.admission.Repositories;

import com.edupack.admission.Models.AdmissionSelectionCritea;
import com.edupack.commons.jpa.BaseDao;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface AdmissionSelectionCriteriaRepository extends BaseDao<AdmissionSelectionCritea> {

    @Query("select c from AdmissionSelectionCritea c where c.deleted = false and (" +
            "lower(c.name) like lower(concat('%', :q, '%')) or " +
            "lower(c.formula) like lower(concat('%', :q, '%')) or " +
            "lower(c.description) like lower(concat('%', :q, '%')))")
    Page<AdmissionSelectionCritea> search(@Param("q") String query, Pageable pageable);
}
