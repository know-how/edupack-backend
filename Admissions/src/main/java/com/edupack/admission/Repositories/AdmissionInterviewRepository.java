package com.edupack.admission.Repositories;

import com.edupack.admission.Models.AdmissionInterview;
import com.edupack.commons.jpa.BaseDao;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface AdmissionInterviewRepository extends BaseDao<AdmissionInterview> {

    List<AdmissionInterview> findAllByDeletedIsFalseOrderByScheduledDateDesc();

    Optional<AdmissionInterview> findFirstByStudent_IdAndDeletedIsFalseOrderByIdDesc(Long studentId);

    Optional<AdmissionInterview> findFirstByStudent_IdAndStatusAndDeletedIsFalseOrderByIdDesc(Long studentId, String status);

    long countByStudent_IdAndStatusAndDeletedIsFalse(Long studentId, String status);
}
