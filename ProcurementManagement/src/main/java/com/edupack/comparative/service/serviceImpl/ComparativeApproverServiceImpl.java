package com.edupack.comparative.service.serviceImpl;

import com.edupack.commons.jpa.commands.CreateApprover;
import com.edupack.commons.exceptions.InvalidRequestException;
import com.edupack.commons.service.DomainServiceImpl;
import com.edupack.comparative.models.ProcurementComparativeApprover;
import com.edupack.comparative.repositories.ComparativeApproverRepository;
import com.edupack.comparative.service.ComparativeApproverService;
import com.edupack.comparative.service.ComparativeStageService;
import com.edupack.hr.context.models.HumanResourceEmployee;
import com.edupack.hr.context.services.HumanResourceEmployeeService;
import lombok.extern.slf4j.Slf4j;
import lombok.val;

import java.util.List;

import static com.edupack.commons.validations.Validations.validate;

/**
 * @author knowhow
 * @Project IntelliJ IDEA
 * @Package com.edupack.comparative.service.serviceImpl
 * @Date 16/11/2022
 */
@Slf4j
public class ComparativeApproverServiceImpl extends DomainServiceImpl<ProcurementComparativeApprover, CreateApprover,CreateApprover>
implements ComparativeApproverService {
    /* Created by knowhow on 16/11/2022 */

    private final ComparativeApproverRepository comparativeApproverRepository;
    private final HumanResourceEmployeeService humanResourceEmployeeService;
    private final ComparativeStageService comparativeStageService;

    public ComparativeApproverServiceImpl(ComparativeApproverRepository comparativeApproverRepository, HumanResourceEmployeeService humanResourceEmployeeService, ComparativeStageService comparativeStageService) {
        super(comparativeApproverRepository);
        this.comparativeApproverRepository = comparativeApproverRepository;
        this.humanResourceEmployeeService = humanResourceEmployeeService;
        this.comparativeStageService = comparativeStageService;
    }

    @Override
    public ProcurementComparativeApprover create(CreateApprover createApprover) {
        try {
            validate(createApprover);
            val approver = humanResourceEmployeeService.findById(createApprover.getApprover());
            val stage = comparativeStageService.findById(createApprover.getStage());
            if(comparativeApproverRepository.existsByStageAndApprover(stage,approver)){
                throw new InvalidRequestException("Approver with the same details alreade exists");
            }
            ProcurementComparativeApprover procurementRequisitionApprover = new ProcurementComparativeApprover();
            procurementRequisitionApprover.setApprover((List<HumanResourceEmployee>) approver);
//            procurementRequisitionApprover.setStage(stage);
            comparativeApproverRepository.save(procurementRequisitionApprover);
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
            if(comparativeApproverRepository.existsByStageAndApproverAndIdIsNot(createApprover.getStage(),createApprover.getApprover(), createApprover.getId())){
                throw new InvalidRequestException("Approver with the same details alreade exists");
            }
            val procurementComparativeApprover = findById(createApprover.getId());
            procurementComparativeApprover.setApprover((List<HumanResourceEmployee>) approver);
            procurementComparativeApprover.setStage(stage);
            comparativeApproverRepository.save(procurementComparativeApprover);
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
 