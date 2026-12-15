package com.edupack.hostelmanagement.Repositories;

import com.edupack.admission.Models.AdmissionStudent;
import com.edupack.commons.jpa.BaseDao;
import com.edupack.hostelmanagement.Models.Enums.HostelRequestStatus;
import com.edupack.hostelmanagement.Models.HostelRequest;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Collection;
import java.util.List;

@Repository
public interface HostelRequestRepository extends BaseDao<HostelRequest> {

    @Query("select count(r) > 0 from HostelRequest r " +
            "where r.student = :student and r.deleted = false and r.status in :statuses")
    boolean existsByStudentAndStatusIn(@Param("student") AdmissionStudent student,
                                       @Param("statuses") Collection<HostelRequestStatus> statuses);

    List<HostelRequest> findByDeletedFalseOrderByCreatedDateDesc();

    List<HostelRequest> findByStudent_IdAndDeletedFalseOrderByCreatedDateDesc(Long studentId);

    long countByDeletedFalse();

    long countByDeletedFalseAndStatus(HostelRequestStatus status);
}
