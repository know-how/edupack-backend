package com.edupack.admission.Repositories;

import com.edupack.admission.Models.AdmissionStudent;
import com.edupack.admission.Models.Enums.ApplictionProgress;
import com.edupack.commons.jpa.BaseDao;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

/**
 * @author knowhow
 * @Project IntelliJ IDEA
 * @Package com.edupack.hr.com.edupack.settings.com.edupac.Repositories
 * @Date 9/11/2022
 */
@Repository
public interface AdmissionStudentRepository extends BaseDao<AdmissionStudent> {

//    Optional<AdmissionStudent> findByEmail(String email);
//
//    Optional<AdmissionStudent> findByContact(String contact);
//    List<AdmissionStudent> findByNationalId(String nationalId);

    boolean existsByEmailOrNationalId(String email,String nationalId);

    @Query("select count(s) from AdmissionStudent s where s.deleted = false")
    long countActive();

    @Query("select count(s) from AdmissionStudent s where s.deleted = false and s.applicationStatus in :statuses")
    long countActiveByStatusIn(@Param("statuses") Collection<ApplictionProgress> statuses);

    @Query("select s.applicationStatus, count(s) from AdmissionStudent s " +
            "where s.deleted = false and s.applicationStatus is not null " +
            "group by s.applicationStatus")
    List<Object[]> countGroupedByStatus();

    @Query("select s from AdmissionStudent s where s.deleted = false and (" +
            "lower(s.firstname) like lower(concat('%', :q, '%')) or " +
            "lower(s.lastname) like lower(concat('%', :q, '%')) or " +
            "lower(s.email) like lower(concat('%', :q, '%')) or " +
            "lower(s.nationalId) like lower(concat('%', :q, '%')) or " +
            "lower(s.studentNumber) like lower(concat('%', :q, '%')) or " +
            "lower(s.applicationCode) like lower(concat('%', :q, '%')))")
    Page<AdmissionStudent> search(@Param("q") String query, Pageable pageable);

    List<AdmissionStudent> findByDeletedIsFalseOrderByIdDesc();

    @Query("select s from AdmissionStudent s where s.deleted = false and s.applicationStatus = :status")
    Page<AdmissionStudent> findByApplicationStatus(@Param("status") ApplictionProgress status, Pageable pageable);

    @Query("select s from AdmissionStudent s where s.deleted = false and s.applicationStatus = :status and (" +
            "lower(s.firstname) like lower(concat('%', :q, '%')) or " +
            "lower(s.lastname) like lower(concat('%', :q, '%')) or " +
            "lower(s.email) like lower(concat('%', :q, '%')) or " +
            "lower(s.nationalId) like lower(concat('%', :q, '%')) or " +
            "lower(s.studentNumber) like lower(concat('%', :q, '%')) or " +
            "lower(s.applicationCode) like lower(concat('%', :q, '%')))")
    Page<AdmissionStudent> searchByApplicationStatus(@Param("status") ApplictionProgress status,
                                                     @Param("q") String query, Pageable pageable);

    @Query("select s from AdmissionStudent s where s.deleted = false and (" +
            "lower(s.email) = lower(:login) or lower(s.studentNumber) = lower(:login) or " +
            "lower(s.applicationCode) = lower(:login))")
    Optional<AdmissionStudent> findByLogin(@Param("login") String login);
}
