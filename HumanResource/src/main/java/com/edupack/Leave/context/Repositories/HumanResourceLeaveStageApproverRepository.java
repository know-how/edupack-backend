package com.edupack.Leave.context.Repositories;

import com.edupack.Leave.context.Models.HumanResourceLeaveStageApprover;
import com.edupack.commons.jpa.BaseDao;
import jakarta.transaction.Transactional;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.Optional;

/**
 * @author knowhow
 * @Project edupack-backend
 * @Package com.edupack.Leave.context.Repositories
 * @Date 15/09/2023
 */
@Repository
public interface HumanResourceLeaveStageApproverRepository extends BaseDao<HumanResourceLeaveStageApprover> {
    @Transactional
    @Modifying
    @Query("DELETE FROM HumanResourceLeaveStageApprover r " +
            "WHERE r.stage.id = :stageId AND r.approver.id = :approverId")
    void deleteByStageIdAndApprover(long stageId, long approverId);

    Optional<HumanResourceLeaveStageApprover> findByApprover_IdAndStage_Id(Long approverId, Long stageId);
}
