package com.edupack.vouchermanagement.Repositories;

import com.edupack.commons.jpa.BaseDao;
import com.edupack.vouchermanagement.Model.VoucherStageApprover;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface VoucherStageApproverRepository extends BaseDao<VoucherStageApprover> {

    List<VoucherStageApprover> findByStageIdOrderByIdAsc(Long stageId);

    List<VoucherStageApprover> findByStageIdAndDeletedFalseOrderByIdAsc(Long stageId);

    boolean existsByStageIdAndEmployeeId(Long stageId, Long employeeId);
}
