package com.edupack.Recruitment.context.services.serviceImpl;

import com.edupack.Recruitment.context.Models.*;
import com.edupack.Recruitment.context.Repositories.*;
import com.edupack.Recruitment.context.services.DTO.ApplicantJobVacantStageHistory;
import com.edupack.Recruitment.context.services.RecruitmentApprovalStageHistoryService;
import com.edupack.Recruitment.context.services.commands.CreateRecruitmentApprovalStageHistory;
import com.edupack.commons.enums.ApprovalStatus;
import com.edupack.commons.service.DomainServiceImpl;
import jakarta.transaction.Transactional;
import lombok.extern.slf4j.Slf4j;
import lombok.val;
import org.springframework.stereotype.Service;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

/**
 * @Author : Knowleldge Kwaramba
 * @Project : edupack-backend
 * @Package : com.edupack.Recruitment.context.services.serviceImpl
 * @DATE : 02/11/2025
 */
@Service
@Slf4j
public class RecruitmentApprovalStageHistoryServiceImpl extends DomainServiceImpl<RecruitmentApprovalStageHistory, CreateRecruitmentApprovalStageHistory, CreateRecruitmentApprovalStageHistory> implements
        RecruitmentApprovalStageHistoryService {

    private final RecruitmentApprovalStageHistoryRepository recruitmentApprovalStageHistoryRepository;
    private final RecruitmentApplicantApprovalStageRepository recruitmentApplicantApprovalStageRepository;
    private final RecruitmentApplicantJobVacantStageRepository recruitmentApplicantJobVacantStageRepository;
    private final RecruitmentApplicantStageApproverRepository recruitmentApplicantStageApproverRepository;
    private final RecruitmentApplicantDetailRepository recruitmentApplicantDetailRepository;
    private final RecruitmentJobVacantRepository recruitmentJobVacantRepository;


    public RecruitmentApprovalStageHistoryServiceImpl(RecruitmentApprovalStageHistoryRepository recruitmentApprovalStageHistoryRepository, RecruitmentApplicantApprovalStageRepository recruitmentApplicantApprovalStageRepository, RecruitmentApplicantJobVacantStageRepository recruitmentApplicantJobVacantStageRepository, RecruitmentApplicantStageApproverRepository recruitmentApplicantStageApproverRepository, RecruitmentApplicantDetailRepository recruitmentApplicantDetailRepository, RecruitmentJobVacantRepository recruitmentJobVacantRepository) {
        super(recruitmentApprovalStageHistoryRepository);
        this.recruitmentApprovalStageHistoryRepository = recruitmentApprovalStageHistoryRepository;
        this.recruitmentApplicantApprovalStageRepository = recruitmentApplicantApprovalStageRepository;
        this.recruitmentApplicantJobVacantStageRepository = recruitmentApplicantJobVacantStageRepository;
        this.recruitmentApplicantStageApproverRepository = recruitmentApplicantStageApproverRepository;
        this.recruitmentApplicantDetailRepository = recruitmentApplicantDetailRepository;
        this.recruitmentJobVacantRepository = recruitmentJobVacantRepository;
    }

    @Override
    protected Class<RecruitmentApprovalStageHistory> getEntityClass() {
        return null;
    }

    @Transactional //Wrap the entire operation in a transaction
    @Override
    public RecruitmentApprovalStageHistory create(CreateRecruitmentApprovalStageHistory createRecruitmentApprovalStageHistory) {
        log.info("Creating RecruitmentApprovalStageHistory for stage ID: {}, applicant ID: {}, vacant ID: {}",
                createRecruitmentApprovalStageHistory.getStage(),
                createRecruitmentApprovalStageHistory.getApplicant(),
                createRecruitmentApprovalStageHistory.getVacant());

        try {
            System.out.println(createRecruitmentApprovalStageHistory);
            // 1. Fetch Related Entities (Fail Fast)
            RecruitmentApplicantApprovalStage stage = recruitmentApplicantApprovalStageRepository.findById(createRecruitmentApprovalStageHistory.getStage())
                    .orElseThrow(() -> new IllegalArgumentException("Recruitment approval Stage does not exist"));
            RecruitmentApplicantStageApprover approver = recruitmentApplicantStageApproverRepository.findByApprover_IdAndStage_Id(createRecruitmentApprovalStageHistory.getApprover(), createRecruitmentApprovalStageHistory.getStage())
                    .orElseThrow(() -> new IllegalArgumentException("Approver is not allowed to approve this stage"));
            RecruitmentApplicantDetail applicant = recruitmentApplicantDetailRepository.findById(createRecruitmentApprovalStageHistory.getApplicant())
                    .orElseThrow(() -> new IllegalArgumentException("Applicant does not exist"));
            RecruitmentJobVacant vacant = recruitmentJobVacantRepository.findById(createRecruitmentApprovalStageHistory.getVacant())
                    .orElseThrow(() -> new IllegalArgumentException("Job vacant does not exist"));

            //2. Create RecruitmentApprovalStageHistory Entity
            RecruitmentApprovalStageHistory recruitmentApprovalStageHistory = RecruitmentApprovalStageHistory.fromCommand(createRecruitmentApprovalStageHistory);
            recruitmentApprovalStageHistory.setStageApprover(approver);
            recruitmentApprovalStageHistory.setStage(stage);
            recruitmentApprovalStageHistory.setApplicant(applicant);
            recruitmentApprovalStageHistory.setVacant(vacant);
            recruitmentApprovalStageHistory.setComment(createRecruitmentApprovalStageHistory.getComment());
            recruitmentApprovalStageHistory.setOutcome(createRecruitmentApprovalStageHistory.getOutcome());

            //3. Handle Stage Transitions based on Outcome
            updateApplicantJobVacantStage(applicant, vacant, stage, createRecruitmentApprovalStageHistory.getOutcome());

            //4. Save and Return
            return recruitmentApprovalStageHistoryRepository.save(recruitmentApprovalStageHistory);
//            log.info("Successfully created RecruitmentApprovalStageHistory with ID: {}", savedHistory.getId());
//            return savedHistory;


        } catch (Exception e) {
            log.error("Error creating RecruitmentApprovalStageHistory: {}", e.getMessage(), e);
            throw new RuntimeException(e.getMessage());  //Improve the exception message
        }
    }

    @Override
    public RecruitmentApprovalStageHistory update(CreateRecruitmentApprovalStageHistory createRecruitmentApprovalStageHistory) {
        return null;
    }

    @Override
    public Collection<RecruitmentApprovalStageHistory> getStageHistories(Long applicantId, Long vacantId) {
        try{
            val applicant = recruitmentApplicantDetailRepository.findById(applicantId)
                    .orElseThrow(() -> new IllegalArgumentException("Applicant does not exist"));

            val vacant = recruitmentJobVacantRepository.findById(vacantId)
                    .orElseThrow(() -> new IllegalArgumentException("Job vacant does not exist"));

            return recruitmentApprovalStageHistoryRepository.findAllByApplicantAndVacant(applicant, vacant);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public ApplicantJobVacantStageHistory getApplicantJobVacantStageHistories(Long applicantId, Long vacantId) {
        try{
//            System.out.print("applicant:: "+applicantId);
//            System.out.print("\n vacant:: "+applicantId);
            val applicantJobVacantStageHistory = new ApplicantJobVacantStageHistory();
            val applicantData = recruitmentApplicantDetailRepository.findById(applicantId).orElseThrow(() -> new IllegalArgumentException("Applicant does not exist"));
            val vacantData = recruitmentJobVacantRepository.findById(vacantId).orElseThrow(() -> new IllegalArgumentException("Vacant does not exist"));
            val currentStage = recruitmentApplicantJobVacantStageRepository.findById(applicantId).orElseThrow(() -> new IllegalArgumentException("Applicant current stage does not exist"));
            val histories = recruitmentApprovalStageHistoryRepository.findAllByApplicantAndVacant(applicantData, vacantData);

//            System.out.print("\n histories:: "+histories);

            applicantJobVacantStageHistory.setRecruitmentApplicantJobVacantStage(currentStage);
            applicantJobVacantStageHistory.setRecruitmentApprovalStageHistoryList((List<RecruitmentApprovalStageHistory>) histories);

//            System.out.print("\n Data:: "+applicantJobVacantStageHistory);

            return applicantJobVacantStageHistory;
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public RecruitmentApprovalStageHistory getApplicantJobVacantStageLatestHistory(Long applicantId, Long vacantId) {
        return recruitmentApprovalStageHistoryRepository.findFirstByApplicant_IdAndVacant_IdOrderByIdDesc(applicantId,vacantId)
                .orElseThrow(() -> new IllegalArgumentException("No history set yet"));
    }

    private void updateApplicantJobVacantStage(RecruitmentApplicantDetail applicant, RecruitmentJobVacant vacant, RecruitmentApplicantApprovalStage currentStage, ApprovalStatus outcome) {

        Optional<RecruitmentApplicantApprovalStage> nextStageOptional = recruitmentApplicantApprovalStageRepository.findFirstByPriorityGreaterThanOrderByPriorityAsc(currentStage.getPriority());
        Optional<RecruitmentApplicantApprovalStage> prevStageOptional = recruitmentApplicantApprovalStageRepository.findFirstByPriorityLessThanOrderByPriorityDesc(currentStage.getPriority());
        Optional<RecruitmentApplicantJobVacantStage> applicantJobStage = recruitmentApplicantJobVacantStageRepository.findFirstByApplicantDetailAndVacant(applicant, vacant);

        RecruitmentApplicantApprovalStage targetStage = currentStage;  // Default to current stage

        switch (outcome) {
            case RETURNED:
                targetStage = prevStageOptional.orElse(currentStage);
                break;
            case APPROVED:
                targetStage = nextStageOptional.orElse(currentStage);
                break;
            case REJECTED:
            case PENDING: //Added pending for completeness
                break; // Remain on the current stage
            default:
                log.warn("Unknown ApprovalStatus: {}", outcome);
                break;
        }

        //Update or Create ApplicantJobVacantStage
        if (applicantJobStage.isPresent()) {
            val data = applicantJobStage.get();
            data.setStage(targetStage);
            recruitmentApplicantJobVacantStageRepository.save(data);
        } else {
            RecruitmentApplicantJobVacantStage newApplicantJobStage = new RecruitmentApplicantJobVacantStage();
            newApplicantJobStage.setApplicantDetail(applicant);
            newApplicantJobStage.setVacant(vacant);
            newApplicantJobStage.setStage(targetStage);
            recruitmentApplicantJobVacantStageRepository.save(newApplicantJobStage);
        }

    }
}
