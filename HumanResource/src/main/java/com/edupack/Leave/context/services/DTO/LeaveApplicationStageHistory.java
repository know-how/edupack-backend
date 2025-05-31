package com.edupack.Leave.context.services.DTO;

import com.edupack.Leave.context.Models.HumanResourceLeaveApprovalStageHistory;
import com.edupack.Leave.context.Models.HumanResourceLeaveTypeApplicantStage;
import lombok.Data;

import java.util.List;

/**
 * @Author : Knowleldge Kwaramba
 * @Project : edupack-backend
 * @Package : com.edupack.Leave.context.services.DTO
 * @DATE : 05/27/2025
 */
@Data
public class LeaveApplicationStageHistory {
    private HumanResourceLeaveTypeApplicantStage humanResourceLeaveTypeApplicantStage;

    private List<HumanResourceLeaveApprovalStageHistory> humanResourceLeaveApprovalStageHistoryList;
}
