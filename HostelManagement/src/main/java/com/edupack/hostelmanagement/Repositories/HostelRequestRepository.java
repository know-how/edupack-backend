package com.edupack.hostelmanagement.Repositories;

import com.edupack.admission.Models.AdmissionStudent;
import com.edupack.commons.jpa.BaseDao;
import com.edupack.hostelmanagement.Models.HostelRequest;
import org.springframework.stereotype.Repository;

/**
 * @author knowhow
 * @Project IntelliJ IDEA
 * @Package com.edupack.hostelmanagement.Repositories
 * @Date 28/7/2023
 */
@Repository
public interface HostelRequestRepository extends BaseDao<HostelRequest> {
    boolean existsByStudentAndIs_completeFalse(AdmissionStudent student, Boolean is_completed);
    boolean existsByStudentAndIs_completedFalseAndIdIsNot(AdmissionStudent student, Boolean is_completed);
}
