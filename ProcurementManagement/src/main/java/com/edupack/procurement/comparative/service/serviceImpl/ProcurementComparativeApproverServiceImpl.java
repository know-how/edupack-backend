package com.edupack.procurement.comparative.service.serviceImpl;

import com.edupack.commons.jpa.commands.CreateApprover;
import com.edupack.commons.exceptions.InvalidRequestException;
import com.edupack.commons.service.DomainServiceImpl;
import com.edupack.procurement.comparative.Models.ProcurementComparativeApprover;
import com.edupack.procurement.comparative.Repositories.ProcurementComparativeApproverRepository;
import com.edupack.procurement.comparative.service.ProcurementComparativeApproverService;
import com.edupack.procurement.comparative.service.ProcurementComparativeStageService;
import com.edupack.Hr.context.Models.HumanResourceEmployee;
import com.edupack.Hr.context.services.HumanResourceEmployeeService;
import lombok.extern.slf4j.Slf4j;
import lombok.val;

import java.util.List;

import static com.edupack.commons.validations.Validations.validate;

/**
 * @author knowhow
 * @Project IntelliJ IDEA
 * @Package com.edupack.procurement.comparative.service.serviceImpl
 * @Date 16/11/2022
 */
@Slf4j
public class ProcurementComparativeApproverServiceImpl extends DomainServiceImpl<ProcurementComparativeApprover, CreateApprover,CreateApprover>
implements ProcurementComparativeApproverService {
    /* Created by knowhow on 16/11/2022 */

    private final ProcurementComparativeApproverRepository procurementComparativeApproverRepository;
    private final HumanResourceEmployeeService humanResourceEmployeeService;
    private final ProcurementComparativeStageService comparativeStageService;

    public ProcurementComparativeApproverServiceImpl(ProcurementComparativeApproverRepository procurementComparativeApproverRepository, HumanResourceEmployeeService humanResourceEmployeeService, ProcurementComparativeStageService comparativeStageService) {
        super(procurementComparativeApproverRepository);
        this.procurementComparativeApproverRepository = procurementComparativeApproverRepository;
        this.humanResourceEmployeeService = humanResourceEmployeeService;
        this.comparativeStageService = comparativeStageService;
    }

    @Override
    public ProcurementComparativeApprover create(CreateApprover createApprover) {
        try {
            validate(createApprover);
            val approver = humanResourceEmployeeService.findById(createApprover.getApprover());
            val stage = comparativeStageService.findById(createApprover.getStage());
            if(procurementComparativeApproverRepository.existsByStageAndApprover(stage,approver)){
                throw new InvalidRequestException("Approver with the same details alreade exists");
            }
            ProcurementComparativeApprover procurementRequisitionApprover = new ProcurementComparativeApprover();
            procurementRequisitionApprover.setApprover((List<HumanResourceEmployee>) approver);
//            procurementRequisitionApprover.setStage(stage);
            procurementComparativeApproverRepository.save(procurementRequisitionApprover);
            return procurementRequisitionApprover;
        }catch (Exception ex) {
            log.error("### Error message : {}", ex.getMessage());
            log.error("### Error : ", ex);
            throw new InvalidRequestException("Error creating record");
        }
    }

    @Override
    public ProcurementComparativeApprover update(CreateApprover createApprover) {
        try {
            validate(createApprover);
            val approver = humanResourceEmployeeService.findById(createApprover.getApprover());
            val stage = comparativeStageService.findById(createApprover.getStage());
            if(procurementComparativeApproverRepository.existsByStageAndApproverAndIdIsNot(createApprover.getStage(),createApprover.getApprover(), createApprover.getId())){
                throw new InvalidRequestException("Approver with the same details alreade exists");
            }
            val procurementComparativeApprover = findById(createApprover.getId());
            procurementComparativeApprover.setApprover((List<HumanResourceEmployee>) approver);
            procurementComparativeApprover.setStage(stage);
            procurementComparativeApproverRepository.save(procurementComparativeApprover);
            return procurementComparativeApprover;
        }catch (Exception ex) {
            log.error("### Error message : {}", ex.getMessage());
            log.error("### Error : ", ex);
            throw new InvalidRequestException("Error creating record");
        }
    }

    @Override
    protected Class<ProcurementComparativeApprover> getEntityClass() {
        return null;
    }
}
 