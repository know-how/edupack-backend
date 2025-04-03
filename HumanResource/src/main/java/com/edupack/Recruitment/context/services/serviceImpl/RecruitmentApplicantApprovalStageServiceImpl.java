package com.edupack.Recruitment.context.services.serviceImpl;

import com.edupack.Recruitment.context.Models.RecruitmentApplicantApprovalStage;
import com.edupack.Recruitment.context.Repositories.RecruitmentApplicantApprovalStageRepository;
import com.edupack.Recruitment.context.services.RecruitmentApplicantApprovalStageService;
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
 * @Project IntelliJ IDEA
 * @Package com.edupack.Recruitment.context.com.edupack.projects.services.serviceImpl
 * @Date 5/3/2023
 */
@Slf4j
@Service
public class RecruitmentApplicantApprovalStageServiceImpl extends DomainServiceImpl<RecruitmentApplicantApprovalStage, CreateStage, CreateStage>
implements RecruitmentApplicantApprovalStageService {
    /* Created by knowhow on 5/3/2023 */

    private final RecruitmentApplicantApprovalStageRepository recruitmentApplicantApprovalStageRepository;
    private Object stage;

    public RecruitmentApplicantApprovalStageServiceImpl(RecruitmentApplicantApprovalStageRepository recruitmentApplicantApprovalStageRepository) {
        super(recruitmentApplicantApprovalStageRepository);
        this.recruitmentApplicantApprovalStageRepository = recruitmentApplicantApprovalStageRepository;
    }

    @Override
    public RecruitmentApplicantApprovalStage create(CreateStage createStage) {
        try {
            if(recruitmentApplicantApprovalStageRepository.existsByName(createStage.getName())){
                throw new InvalidRequestException("Stage already exists");
            }
            val stage = RecruitmentApplicantApprovalStage.fromCommand(createStage);
            return recruitmentApplicantApprovalStageRepository.save(stage);
        }catch (Exception ex) {
            log.error("### Error message : {}", ex.getMessage());
            log.error("### Error : ", ex);
            throw new InvalidRequestException("Error creating record");
        }
    }

    @Override
    public RecruitmentApplicantApprovalStage update(CreateStage updateStage) {
        try {
//            validate(updateApplicant);
            if(recruitmentApplicantApprovalStageRepository.existsByNameAndIdIsNot(updateStage.getName(), updateStage.getId())){
                throw new InvalidRequestException("Stage already exists");
            }
            val stage = findById(updateStage.getId());
            stage.update(updateStage);
            return recruitmentApplicantApprovalStageRepository.save(stage);
        }catch (Exception ex) {
            log.error("### Error message : {}", ex.getMessage());
            log.error("### Error : ", ex);
            throw new InvalidRequestException("Error updating record");
        }
    }

    @Override
    protected Class<RecruitmentApplicantApprovalStage> getEntityClass() {
        return null;
    }

    @Override
    public Integer findMinimum() {
        return recruitmentApplicantApprovalStageRepository.min();
    }

    @Override
    public RecruitmentApplicantApprovalStage findByPriority(int priority) {
        return recruitmentApplicantApprovalStageRepository.findByPriority(priority)
                .orElseThrow(()->new RecordNotFoundException("Record not found"));
    }

    @Override
    public Integer findMax() {
        return recruitmentApplicantApprovalStageRepository.max();
    }

    @Override
    public RecruitmentApplicantApprovalStage setPriorities(List<Arrays> priority) {
        return null;
    }

    @Override
    public RecruitmentApplicantApprovalStage getFinalStage() {
        try{
            val finalPriority = recruitmentApplicantApprovalStageRepository.max();

            return recruitmentApplicantApprovalStageRepository.findByPriority(finalPriority)
                    .orElseThrow(()->new RecordNotFoundException("Record not found"));
        }catch (Exception ex) {
            log.error("### Error message : {}", ex.getMessage());
            throw new InvalidRequestException(ex.getMessage());
        }
    }

//    @Override
//    public RecruitmentApplicantApprovalStage setPriorities(List<String> priority) {
//        try {
////            priority.forEach(stage->{
////                System.out.println(stage.hashCode());
//////                val stage_ = findById(stage);
////            });
////            for (int i = 0; i < priority.size(); i++) {
//                System.out.println(priority);
////            }
//            return null;
////            stage.update(updateStage);
////            return recruitmentApplicantApprovalStageRepository.save(stage);
//        }catch (Exception ex) {
//            log.error("### Error message : {}", ex.getMessage());
//            log.error("### Error : ", ex);
//            throw new InvalidRequestException("Error updating record");
//        }
////        return null;
//    }
}
 