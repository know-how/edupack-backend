package com.edupack.procurement.services;

import com.edupack.procurement.Model.ProcurementRfqHeader;
import com.edupack.procurement.Model.ProcurementRfqHistory;
import com.edupack.procurement.Model.ProcurementRfqLine;
import com.edupack.procurement.Model.ProcurementRfqResponse;
import com.edupack.procurement.Model.ProcurementRfqStage;
import com.edupack.procurement.Model.ProcurementRfqStageApprover;
import com.edupack.procurement.services.commands.AddRfqStageApproverCommand;
import com.edupack.procurement.services.commands.CreateRfqCommand;
import com.edupack.procurement.services.commands.CreateRfqResponseCommand;
import com.edupack.procurement.services.commands.CreateRfqStageCommand;
import com.edupack.procurement.services.commands.RfqDecisionCommand;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;

public interface RfqService {

    ProcurementRfqHeader create(CreateRfqCommand command);

    ProcurementRfqHeader findById(Long id);

    Page<ProcurementRfqHeader> findAll(Pageable pageable);

    List<ProcurementRfqLine> findLines(Long rfqId);

    List<ProcurementRfqResponse> findResponses(Long rfqId);

    ProcurementRfqResponse addResponse(Long rfqId, CreateRfqResponseCommand command);

    ProcurementRfqHeader close(Long rfqId);

    List<ProcurementRfqStage> listStages();

    ProcurementRfqStage createStage(CreateRfqStageCommand command);

    ProcurementRfqStage updateStage(Long id, CreateRfqStageCommand command);

    void deleteStage(Long id);

    ProcurementRfqStageApprover addStageApprover(Long stageId, AddRfqStageApproverCommand command);

    List<ProcurementRfqStageApprover> listStageApprovers(Long stageId);

    List<ProcurementRfqHistory> history(Long rfqId);

    ProcurementRfqHeader approve(Long rfqId, RfqDecisionCommand command);

    ProcurementRfqHeader reject(Long rfqId, RfqDecisionCommand command);
}
