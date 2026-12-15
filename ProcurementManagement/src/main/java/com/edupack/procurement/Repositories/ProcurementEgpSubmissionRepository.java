package com.edupack.procurement.Repositories;

import com.edupack.commons.jpa.BaseDao;
import com.edupack.procurement.Model.ProcurementEgpSubmission;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ProcurementEgpSubmissionRepository extends BaseDao<ProcurementEgpSubmission> {

    List<ProcurementEgpSubmission> findByRfqIdOrderByIdDesc(Long rfqId);
}
