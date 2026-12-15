package com.edupack.admission.Repositories;

import com.edupack.admission.Models.AdmissionStudentQualification;
import com.edupack.commons.jpa.BaseDao;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface AdmissionStudentQualificationRepository extends BaseDao<AdmissionStudentQualification> {

    List<AdmissionStudentQualification> findAllByStudent_IdAndDeletedIsFalseOrderByIdAsc(Long studentId);
}
