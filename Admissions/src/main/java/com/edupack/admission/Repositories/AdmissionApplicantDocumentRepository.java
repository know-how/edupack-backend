package com.edupack.admission.Repositories;

import com.edupack.admission.Models.AdmissionApplicantDocument;
import com.edupack.commons.jpa.BaseDao;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface AdmissionApplicantDocumentRepository extends BaseDao<AdmissionApplicantDocument> {

    List<AdmissionApplicantDocument> findAllByStatusAndDeletedIsFalseOrderByUploadedDateDesc(String status);

    List<AdmissionApplicantDocument> findAllByStudent_IdAndDeletedIsFalseOrderByUploadedDateDesc(Long studentId);
}
