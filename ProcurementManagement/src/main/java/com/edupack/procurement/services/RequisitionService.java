package com.edupack.procurement.services;

import com.edupack.procurement.Model.ProcurementRequisitionHeader;
import com.edupack.procurement.Model.ProcurementRequisitionHistory;
import com.edupack.procurement.Model.ProcurementRequisitionLine;
import com.edupack.procurement.Model.ProcurementRequisitionStage;
import com.edupack.procurement.Model.ProcurementRequisitionStageApprover;
import com.edupack.procurement.services.commands.AddRequisitionStageApproverCommand;
import com.edupack.procurement.services.commands.CreateRequisitionCommand;
import com.edupack.procurement.services.commands.CreateRequisitionStageCommand;
import com.edupack.procurement.services.commands.DecisionCommand;
import com.edupack.procurement.services.commands.RequisitionDecisionCommand;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;

public interface RequisitionService {

    ProcurementRequisitionHeader create(CreateRequisitionCommand command);

    ProcurementRequisitionHeader findById(Long id);

    Page<ProcurementRequisitionHeader> findAll(Pageable pageable);

    List<ProcurementRequisitionLine> findLines(Long headerId);

    ProcurementRequisitionLine approveLine(Long lineId, DecisionCommand command);

    ProcurementRequisitionLine rejectLine(Long lineId, DecisionCommand command);

    List<ProcurementRequisitionHistory> findHistory(Long lineId);

    List<ProcurementRequisitionHistory> history(Long requisitionId);

    ProcurementRequisitionHeader approve(Long requisitionId, RequisitionDecisionCommand command);

    ProcurementRequisitionHeader reject(Long requisitionId, RequisitionDecisionCommand command);

    List<ProcurementRequisitionStage> listStages();

    ProcurementRequisitionStage createStage(CreateRequisitionStageCommand command);

    ProcurementRequisitionStage updateStage(Long id, CreateRequisitionStageCommand command);

    void deleteStage(Long id);

    ProcurementRequisitionStageApprover addStageApprover(Long stageId,
                                                         AddRequisitionStageApproverCommand command);

    List<ProcurementRequisitionStageApprover> listStageApprovers(Long stageId);
}
