package com.edupack.admission.Repositories;

import com.edupack.admission.Models.AdmissionProgramQuota;
import com.edupack.commons.jpa.BaseDao;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface AdmissionProgramQuotaRepository extends BaseDao<AdmissionProgramQuota> {

    List<AdmissionProgramQuota> findAllByDeletedIsFalseOrderByIdAsc();

    @Query("select q from AdmissionProgramQuota q " +
            "left join q.program p left join p.program cp left join q.session s " +
            "where q.deleted = false and (" +
            "lower(cp.name) like lower(concat('%', :q, '%')) or " +
            "lower(cp.code) like lower(concat('%', :q, '%')) or " +
            "lower(s.name) like lower(concat('%', :q, '%')))")
    Page<AdmissionProgramQuota> search(@Param("q") String query, Pageable pageable);
}
