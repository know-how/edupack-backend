package com.edupack.Leave.context.services.serviceImpl;

import com.edupack.Leave.context.Models.HumanResourceLeaveApprovalStage;
import com.edupack.Leave.context.Repositories.HumanResourceLeaveApprovalStageRepository;
import com.edupack.Leave.context.services.HumanResourceLeaveApprovalStageService;
import com.edupack.commons.exceptions.InvalidRequestException;
import com.edupack.commons.exceptions.RecordNotFoundException;
import com.edupack.commons.jpa.commands.CreateStage;
import com.edupack.commons.service.DomainServiceImpl;
import lombok.extern.slf4j.Slf4j;
import lombok.val;
import org.springframework.stereotype.Service;

import java.util.Arrays;
import java.util.List;

/**
 * @author knowhow
 * @Project edupack-backend
 * @Package com.edupack.Leave.context.services.serviceImpl
 * @Date 15/09/2023
 */
@Service
@Slf4j
public class HumanResourceLeaveApprovalStageServiceImpl extends DomainServiceImpl<HumanResourceLeaveApprovalStage, CreateStage,CreateStage>  implements
        HumanResourceLeaveApprovalStageService {

    private final HumanResourceLeaveApprovalStageRepository humanResourceLeaveApprovalStageRepository;

    private Object stage;
    public HumanResourceLeaveApprovalStageServiceImpl(HumanResourceLeaveApprovalStageRepository humanResourceLeaveApprovalStageRepository) {
        super(humanResourceLeaveApprovalStageRepository);
        this.humanResourceLeaveApprovalStageRepository = humanResourceLeaveApprovalStageRepository;
    }

    @Override
    public Integer findMinimum() {
        return humanResourceLeaveApprovalStageRepository.min();
    }

    @Override
    public HumanResourceLeaveApprovalStage findByPriority(int priority) {
        return humanResourceLeaveApprovalStageRepository.findByPriority(priority)
                .orElseThrow(()->new RecordNotFoundException("Record not found"));
    }

    @Override
    public Integer findMax() {
        return humanResourceLeaveApprovalStageRepository.max();
    }

    @Override
    public HumanResourceLeaveApprovalStage setPriorities(List<Arrays> priority) {
        return null;
    }

    @Override
    public HumanResourceLeaveApprovalStage create(CreateStage createStage) {
        try {
            if(humanResourceLeaveApprovalStageRepository.existsByName(createStage.getName())){
                throw new InvalidRequestException("Stage already exists");
            }
            val stage = HumanResourceLeaveApprovalStage.fromCommand(createStage);
            return humanResourceLeaveApprovalStageRepository.save(stage);
        }catch (Exception ex) {
            log.error("### Error message : {}", ex.getMessage());
            log.error("### Error : ", ex);
            throw new InvalidRequestException("Error creating record");
        }
    }

    @Override
    public HumanResourceLeaveApprovalStage update(CreateStage updateStage) {
        try {
//            validate(updateApplicant);
            if(humanResourceLeaveApprovalStageRepository.existsByNameAndIdIsNot(updateStage.getName(), updateStage.getId())){
                throw new InvalidRequestException("Stage already exists");
            }
            val stage = findById(updateStage.getId());
            stage.update(updateStage);
            return humanResourceLeaveApprovalStageRepository.save(stage);
        }catch (Exception ex) {
            log.error("### Error message : {}", ex.getMessage());
            log.error("### Error : ", ex);
            throw new InvalidRequestException("Error updating record");
        }
    }

    @Override
    protected Class<HumanResourceLeaveApprovalStage> getEntityClass() {
        return null;
    }
}
