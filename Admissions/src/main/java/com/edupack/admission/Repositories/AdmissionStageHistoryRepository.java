package com.edupack.admission.Repositories;

import com.edupack.admission.Models.AdmissionStageHistory;
import com.edupack.admission.Models.AdmissionStudent;
import com.edupack.commons.jpa.BaseDao;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * @author knowhow
 * @Project IntelliJ IDEA
 * @Package com.edupack.admission.com.edupack.settings.com.edupac.Repositories
 * @Date 11/11/2022
 */

@Repository
public interface AdmissionStageHistoryRepository extends BaseDao<AdmissionStageHistory> {
    Optional<AdmissionStageHistory> findByStudent(AdmissionStudent student);

    @Query("select count(distinct h.student) from AdmissionStageHistory h " +
            "where h.deleted = false and h.student.deleted = false " +
            "and lower(h.stage.name) like lower(concat('%', :name, '%'))")
    long countDistinctStudentsAtStageNamed(@Param("name") String name);

    @Query("select h from AdmissionStageHistory h " +
            "where h.deleted = false and h.student.deleted = false " +
            "order by h.lastModifiedDate desc")
    List<AdmissionStageHistory> findLatest(Pageable pageable);
}
