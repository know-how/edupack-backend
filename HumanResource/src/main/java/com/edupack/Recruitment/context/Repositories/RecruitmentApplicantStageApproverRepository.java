package com.edupack.Recruitment.context.Repositories;

import com.edupack.Hr.context.Models.HumanResourceEmployee;
import com.edupack.Recruitment.context.Models.RecruitmentApplicantApprovalStage;
import com.edupack.Recruitment.context.Models.RecruitmentApplicantStageApprover;
import com.edupack.commons.jpa.BaseDao;
import jakarta.transaction.Transactional;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.Optional;

/**
 * @author knowhow
 * @Project IntelliJ IDEA
 * @Package com.edupack.Recruitment.context.repositories
 * @Date 5/3/2023
 */
@Repository
public interface RecruitmentApplicantStageApproverRepository extends BaseDao<RecruitmentApplicantStageApprover> {
    @Transactional
    @Modifying
    @Query("DELETE FROM RecruitmentApplicantStageApprover r " +
            "WHERE r.stage.id = :stageId AND r.approver.id = :approverId")
    void deleteByStageIdAndApprover(long stageId, long approverId);

    Optional<RecruitmentApplicantStageApprover> findByApprover_IdAndStage_Id(Long approverId, Long stageId);

}
