package com.edupack.requisition.service.serviceImpl;

import com.edupack.common.commands.CreateApprover;
import com.edupack.commons.exceptions.InvalidRequestException;
import com.edupack.commons.service.DomainServiceImpl;
import com.edupack.comparative.models.ProcurementComparativeApprover;
import com.edupack.hr.context.models.HumanResourceEmployee;
import com.edupack.hr.context.services.HumanResourceEmployeeService;
import com.edupack.requisition.models.ProcurementRequisitionApprover;
import com.edupack.requisition.repositories.RequisitionApproverRepository;
import com.edupack.requisition.service.RequisitionApproverService;
import com.edupack.requisition.service.RequisitionStageService;
import lombok.extern.slf4j.Slf4j;
import lombok.val;
import org.springframework.stereotype.Service;

import java.util.List;

import static com.edupack.commons.validations.Validations.validate;

/**
 * @author knowhow
 * @Project IntelliJ IDEA
 * @Package com.edupack.comparative.service.serviceImpl
 * @Date 16/11/2022
 */
@Slf4j
@Service
public class RequisitionApproverServiceImpl extends DomainServiceImpl<ProcurementRequisitionApprover, CreateApprover,CreateApprover>
implements RequisitionApproverService {
    /* Created by knowhow on 16/11/2022 */

    private final RequisitionApproverRepository requisitionApproverRepository;
    private final HumanResourceEmployeeService humanResourceEmployeeService;
    private final RequisitionStageService requisitionStageService;

    public RequisitionApproverServiceImpl(RequisitionApproverRepository requisitionApproverRepository,
                                          HumanResourceEmployeeService humanResourceEmployeeService,
                                          RequisitionStageService requisitionStageService) {
        super(requisitionApproverRepository);
        this.requisitionApproverRepository = requisitionApproverRepository;
        this.humanResourceEmployeeService = humanResourceEmployeeService;
        this.requisitionStageService = requisitionStageService;
    }

    @Override
    public ProcurementRequisitionApprover create(CreateApprover createApprover) {
        try {
            validate(createApprover);
            val approver = humanResourceEmployeeService.findById(createApprover.getApprover());
            val stage = requisitionStageService.findById(createApprover.getStage());
            if(requisitionApproverRepository.existsByStageAndApprover(stage,approver)){
                throw new InvalidRequestException("Approver with the same details alreade exists");
            }
            ProcurementRequisitionApprover procurementRequisitionApprover = new ProcurementRequisitionApprover();
            procurementRequisitionApprover.setApprover((List<HumanResourceEmployee>) approver);
            procurementRequisitionApprover.setStage(stage);
            requisitionApproverRepository.save(procurementRequisitionApprover);
            return procurementRequisitionApprover;
        }catch (Exception ex) {
            log.error("### Error message : {}", ex.getMessage());
            log.error("### Error : ", ex);
            throw new InvalidRequestException("Error creating record");
        }
    }

    @Override
    public ProcurementRequisitionApprover update(CreateApprover createApprover) {
        try {
            validate(createApprover);
            val approver = humanResourceEmployeeService.findById(createApprover.getApprover());
            val stage = requisitionStageService.findById(createApprover.getStage());
            if(requisitionApproverRepository.existsByStageAndApproverAndIdIsNot(stage,approver, createApprover.getId())){
                throw new InvalidRequestException("Approver with the same details alreade exists");
            }
            val procurementRequisitionApprover = findById(createApprover.getId());
            procurementRequisitionApprover.setApprover((List<HumanResourceEmployee>) approver);
            procurementRequisitionApprover.setStage(stage);
            requisitionApproverRepository.save(procurementRequisitionApprover);
            return procurementRequisitionApprover;
        }catch (Exception ex) {
            log.error("### Error message : {}", ex.getMessage());
            log.error("### Error : ", ex);
            throw new InvalidRequestException("Error creating record");
        }
    }

    @Override
    protected Class<ProcurementRequisitionApprover> getEntityClass() {
        return null;
    }
}
 