package com.edupack.admission.Repositories;

import com.edupack.admission.Models.AdmissionSession;
import com.edupack.commons.jpa.BaseDao;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface AdmissionSessionRepository extends BaseDao<AdmissionSession> {

    List<AdmissionSession> findAllByDeletedIsFalseOrderByNameAsc();

    @Query("select s from AdmissionSession s where s.deleted = false and (" +
            "lower(s.name) like lower(concat('%', :q, '%')) or " +
            "lower(s.status) like lower(concat('%', :q, '%')))")
    Page<AdmissionSession> search(@Param("q") String query, Pageable pageable);
}
