package com.edupack.procurement.requisition.service.serviceImpl;

import com.edupack.commons.jpa.commands.CreateStage;
import com.edupack.commons.exceptions.InvalidRequestException;
import com.edupack.commons.service.DomainServiceImpl;
import com.edupack.procurement.requisition.Models.ProcurementRequisitionStage;
import com.edupack.procurement.requisition.Repositories.RequisitionStageRepository;
import com.edupack.procurement.requisition.service.RequisitionStageService;
import lombok.extern.slf4j.Slf4j;
import lombok.val;
import org.springframework.stereotype.Service;

import static com.edupack.commons.validations.Validations.validate;

/**
 * @author knowhow
 * @Project IntelliJ IDEA
 * @Package com.edupack.procurement.requisition.service.serviceImpl
 * @Date 16/11/2022
 */
@Slf4j
@Service
public class RequisitionStageServiceImpl extends DomainServiceImpl<ProcurementRequisitionStage, CreateStage, CreateStage> implements
        RequisitionStageService {
    /* Created by knowhow on 16/11/2022 */

    private final RequisitionStageRepository requisitionStageRepository;

    public RequisitionStageServiceImpl(RequisitionStageRepository requisitionStageRepository) {
        super(requisitionStageRepository);
        this.requisitionStageRepository = requisitionStageRepository;
    }

    @Override
    public ProcurementRequisitionStage create(CreateStage createStage) {
        try {
            validate(createStage);
            if(requisitionStageRepository.existsByName(createStage.getName())){
                throw new InvalidRequestException("Stage already exists");
            }
            val stage = ProcurementRequisitionStage.fromCommand(createStage);
            requisitionStageRepository.save(stage);
            return  stage;
        }catch (Exception ex) {
            log.error("### Error message : {}", ex.getMessage());
            log.error("### Error : ", ex);
            throw new InvalidRequestException("Error creating record");
        }
    }

    @Override
    public ProcurementRequisitionStage update(CreateStage updateStage) {
        try {
            validate(updateStage);
            if(requisitionStageRepository.existsByNameAndIdIsNot(updateStage.getName(), updateStage.getId())){
                throw new InvalidRequestException("Department already exists");
            }
            val stage = findById(updateStage.getId());
            stage.update(updateStage);
            return requisitionStageRepository.save(stage);
        }catch (Exception ex) {
            log.error("### Error message : {}", ex.getMessage());
            log.error("### Error : ", ex);
            throw new InvalidRequestException("Error updating record");
        }
    }

    @Override
    protected Class<ProcurementRequisitionStage> getEntityClass() {
        return null;
    }

    @Override
    public Integer findMinimum() {
        return requisitionStageRepository.min();
    }

    @Override
    public ProcurementRequisitionStage findByPriority(int priority) {
        return requisitionStageRepository.findByPriority(priority);
    }

    @Override
    public Integer findMax() {
        return requisitionStageRepository.max();
    }
}
 