package com.edupack.admission.Repositories;

import com.edupack.admission.Models.AdmissionProgram;
import com.edupack.commons.jpa.BaseDao;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

/**
 * @Author : Knowleldge Kwaramba
 * @Project : edupack-backend
 * @Package : com.edupack.admission.Repositories
 * @DATE : 01/17/2025
 */
@Repository
public interface AdmissionProgramRepository extends BaseDao<AdmissionProgram> {

    @Query("select p from AdmissionProgram p left join p.program cp where p.deleted = false and (" +
            "lower(cp.name) like lower(concat('%', :q, '%')) or " +
            "lower(cp.code) like lower(concat('%', :q, '%')))")
    Page<AdmissionProgram> search(@Param("q") String query, Pageable pageable);
}
