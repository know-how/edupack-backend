package com.edupack.admission.services.serviceImpl;

import com.edupack.admission.Models.AdmissionStage;
import com.edupack.admission.Repositories.AdmissionStageRepository;
import com.edupack.commons.exceptions.InvalidRequestException;
import com.edupack.commons.service.DomainServiceImpl;
import com.edupack.admission.services.commands.CreateStageCommand;
import com.edupack.admission.services.AdmissionStageService;
import lombok.extern.slf4j.Slf4j;
import lombok.val;
import org.springframework.stereotype.Service;

import static com.edupack.commons.validations.Validations.validate;

/**
 * @author knowhow
 * @Project IntelliJ IDEA
 * @Package com.edupack.hr.com.edupack.settings.Services
 * @Date 10/11/2022
 */
@Service
@Slf4j
public class AdmissionStageServiceImpl extends DomainServiceImpl<AdmissionStage, CreateStageCommand,CreateStageCommand>
        implements AdmissionStageService {
    private final AdmissionStageRepository admissionStageRepository;

    public AdmissionStageServiceImpl(AdmissionStageRepository admissionStageRepository){
        super(admissionStageRepository);
        this.admissionStageRepository = admissionStageRepository;
    }

    @Override
    public AdmissionStage create(CreateStageCommand createStageCommand) {
        try{
//            validate(createStageCommand);
            if(admissionStageRepository.existsByName(createStageCommand.getName())){
                throw new InvalidRequestException("Admission already exists");
            }
            val stage = AdmissionStage.fromCommand(createStageCommand);
            return admissionStageRepository.save(stage);
        }catch (Exception ex){
            log.error("### Error message : {}", ex.getMessage());
            log.error("### Error : ", ex);
            throw new InvalidRequestException("Error creating record "+ ex);
        }
    }


    @Override
    public AdmissionStage update(CreateStageCommand updateStageCommand) {
        try{
//            validate(updateStageCommand);

            val stageExists = admissionStageRepository.existsByNameAndIdIsNot(updateStageCommand.getName(), updateStageCommand.getId());

            if (stageExists) {
                throw new InvalidRequestException("Another stage with same name already exists");
            }
            val stage = findById(updateStageCommand.getId());

            stage.update(updateStageCommand);
            return admissionStageRepository.save(stage);
        }catch (Exception ex){
            log.error("### Error message : {}", ex.getMessage());
            log.error("### Error : ", ex);
            throw new InvalidRequestException("Error updating record "+ ex);
        }
    }

    @Override
    protected Class<AdmissionStage> getEntityClass() {
        return null;
    }
    /* Created by knowhow on 10/11/2022 */
}
 