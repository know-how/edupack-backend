package com.edupack.procurement.comparative.service.serviceImpl;

import com.edupack.commons.jpa.commands.CreateStage;
import com.edupack.commons.exceptions.InvalidRequestException;
import com.edupack.commons.service.DomainServiceImpl;
import com.edupack.procurement.comparative.Models.ProcurementComparativeStage;
import com.edupack.procurement.comparative.Repositories.ProcurementComparativeStageRepository;
import com.edupack.procurement.comparative.service.ProcurementComparativeStageService;
import lombok.extern.slf4j.Slf4j;
import lombok.val;
import org.springframework.stereotype.Service;

import static com.edupack.commons.validations.Validations.validate;

/**
 * @author knowhow
 * @Project IntelliJ IDEA
 * @Package com.edupack.procurement.comparative.service.serviceImpl
 * @Date 16/11/2022
 */

@Slf4j
@Service
public class ProcurementComparativeStageServiceImpl extends DomainServiceImpl<ProcurementComparativeStage, CreateStage, CreateStage> implements
        ProcurementComparativeStageService {
    /* Created by knowhow on 16/11/2022 */

    private final ProcurementComparativeStageRepository procurementComparativeStageRepository;

    public ProcurementComparativeStageServiceImpl(ProcurementComparativeStageRepository procurementComparativeStageRepository) {
        super(procurementComparativeStageRepository);
        this.procurementComparativeStageRepository = procurementComparativeStageRepository;
    }


    @Override
    public ProcurementComparativeStage create(CreateStage createStage) {
        try {
            validate(createStage);
            if(procurementComparativeStageRepository.existsByName(createStage.getName())){
                throw new InvalidRequestException("Stage already exists");
            }
            val stage = ProcurementComparativeStage.fromCommand(createStage);
            procurementComparativeStageRepository.save(stage);
            return stage;
        }catch (Exception ex) {
            log.error("### Error message : {}", ex.getMessage());
            log.error("### Error : ", ex);
            throw new InvalidRequestException("Error creating record");
        }
    }

    @Override
    public ProcurementComparativeStage update(CreateStage updateStage) {
        try {
            validate(updateStage);
            if(procurementComparativeStageRepository.existsByNameAndIdIsNot(updateStage.getName(), updateStage.getId())){
                throw new InvalidRequestException("Satge already exists");
            }
            val stage = findById(updateStage.getId());
            stage.update(updateStage);
            return procurementComparativeStageRepository.save(stage);
        }catch (Exception ex) {
            log.error("### Error message : {}", ex.getMessage());
            log.error("### Error : ", ex);
            throw new InvalidRequestException("Error updating record");
        }
    }

    @Override
    protected Class<ProcurementComparativeStage> getEntityClass() {
        return null;
    }

    @Override
    public Integer findMinimum() {
        return procurementComparativeStageRepository.min();
    }

    @Override
    public ProcurementComparativeStage findByPriority(Integer priority) {
        return procurementComparativeStageRepository.findByPriority(priority);
    }

    @Override
    public Integer findMax() {
        return procurementComparativeStageRepository.max();
    }
}
 