package com.edupack.Leave.context.Repositories;

import com.edupack.Leave.context.Models.HumanResourcesLeaveStageApprover;
import com.edupack.commons.jpa.BaseDao;
import jakarta.transaction.Transactional;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

/**
 * @author knowhow
 * @Project edupack-backend
 * @Package com.edupack.Leave.context.Repositories
 * @Date 15/09/2023
 */
@Repository
public interface HumanResourcesLeaveStageApproverRepository extends BaseDao<HumanResourcesLeaveStageApprover> {
    @Transactional
    @Modifying
    @Query("DELETE FROM HumanResourcesLeaveStageApprover r " +
            "WHERE r.stage.id = :stageId AND r.approver.id = :approverId")
    void deleteByStageIdAndApprover(long stageId, long approverId);
}
