package com.edupack.admission.Repositories;

import com.edupack.admission.Models.AdmissionSemester;
import com.edupack.commons.jpa.BaseDao;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * @author knowhow
 * @Project IntelliJ IDEA
 * @Package com.edupack.hr.com.edupack.settings.com.edupac.Repositories
 * @Date 12/11/2022
 */
@Repository
public interface AdmissionSemesterRepository extends BaseDao<AdmissionSemester> {

    Optional<AdmissionSemester> findById(long id);
    boolean name(String name);

    boolean existsByNameAndIdIsNot(String name, long id);

    List<AdmissionSemester> findAllByDeletedIsFalse();

    @Query("select s from AdmissionSemester s where s.deleted = false and (" +
            "lower(s.name) like lower(concat('%', :q, '%')) or " +
            "lower(s.description) like lower(concat('%', :q, '%')))")
    Page<AdmissionSemester> search(@Param("q") String query, Pageable pageable);
}
