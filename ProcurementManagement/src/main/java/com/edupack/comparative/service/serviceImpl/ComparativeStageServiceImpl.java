package com.edupack.comparative.service.serviceImpl;

import com.edupack.commons.jpa.commands.CreateStage;
import com.edupack.commons.exceptions.InvalidRequestException;
import com.edupack.commons.service.DomainServiceImpl;
import com.edupack.comparative.models.ProcurementComparativeStage;
import com.edupack.comparative.repositories.ComparativeStageRepository;
import com.edupack.comparative.service.ComparativeStageService;
import lombok.extern.slf4j.Slf4j;
import lombok.val;

import static com.edupack.commons.validations.Validations.validate;

/**
 * @author knowhow
 * @Project IntelliJ IDEA
 * @Package com.edupack.comparative.service.serviceImpl
 * @Date 16/11/2022
 */

@Slf4j
public class ComparativeStageServiceImpl extends DomainServiceImpl<ProcurementComparativeStage, CreateStage, CreateStage> implements
        ComparativeStageService {
    /* Created by knowhow on 16/11/2022 */

    private final ComparativeStageRepository comparativeStageRepository;

    public ComparativeStageServiceImpl(ComparativeStageRepository comparativeStageRepository) {
        super(comparativeStageRepository);
        this.comparativeStageRepository = comparativeStageRepository;
    }


    @Override
    public ProcurementComparativeStage create(CreateStage createStage) {
        try {
            validate(createStage);
            if(comparativeStageRepository.existsByName(createStage.getName())){
                throw new InvalidRequestException("Stage already exists");
            }
            val stage = ProcurementComparativeStage.fromCommand(createStage);
            comparativeStageRepository.save(stage);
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
            if(comparativeStageRepository.existsByNameAndIdIsNot(updateStage.getName(), updateStage.getId())){
                throw new InvalidRequestException("Satge already exists");
            }
            val stage = findById(updateStage.getId());
            stage.update(updateStage);
            return comparativeStageRepository.save(stage);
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
}
 