package com.edupack.Leave.context.services.serviceImpl;

import com.edupack.Hr.context.Repositories.HumanResourceEmployeeRepository;
import com.edupack.Leave.context.Models.*;
import com.edupack.Leave.context.Repositories.*;
import com.edupack.Leave.context.services.DTO.LeaveApplicationStageHistory;
import com.edupack.Leave.context.services.HumanResourceLeaveApprovalStageHistoryService;
import com.edupack.Leave.context.services.commands.CreateLeaveApprovalStageHistory;
import com.edupack.Recruitment.context.Models.RecruitmentApprovalStageHistory;
import com.edupack.Recruitment.context.services.DTO.ApplicantJobVacantStageHistory;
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
 * @Package : com.edupack.Leave.context.services.serviceImpl
 * @DATE : 05/27/2025
 */
@Service
@Slf4j
public class HumanResourceLeaveApprovalStageHistoryServiceImpl extends DomainServiceImpl<HumanResourceLeaveApprovalStageHistory, CreateLeaveApprovalStageHistory,CreateLeaveApprovalStageHistory>  implements
        HumanResourceLeaveApprovalStageHistoryService {
    private final HumanResourceLeaveApprovalStageHistoryRepository humanResourceLeaveApprovalStageHistoryRepository;
    private final HumanResourceLeaveApprovalStageRepository humanResourceLeaveApprovalStageRepository;
    private final HumanResourceLeaveTypeRepsoitory humanResourceLeaveTypeRepsoitory;
    private final HumanResourceLeaveStageApproverRepository humanResourceLeaveStageApproverRepository;
    private final HumanResourceLeaveApplicationRepository humanResourceLeaveApplicationRepository;
    private final HumanResourceLeaveTypeApplicantStageRepository humanResourceLeaveTypeApplicantStageRepository;

    public HumanResourceLeaveApprovalStageHistoryServiceImpl(HumanResourceLeaveApprovalStageHistoryRepository humanResourceLeaveApprovalStageHistoryRepository, HumanResourceLeaveApprovalStageRepository humanResourceLeaveApprovalStageRepository, HumanResourceLeaveTypeRepsoitory humanResourceLeaveTypeRepsoitory, HumanResourceLeaveStageApproverRepository humanResourceLeaveStageApproverRepository, HumanResourceEmployeeRepository humanResourceEmployeeRepository, HumanResourceLeaveApplicationRepository humanResourceLeaveApplicationRepository, HumanResourceLeaveTypeApplicantStageRepository humanResourceLeaveTypeApplicantStageRepository) {
        super(humanResourceLeaveApprovalStageHistoryRepository);
        this.humanResourceLeaveApprovalStageHistoryRepository = humanResourceLeaveApprovalStageHistoryRepository;
        this.humanResourceLeaveApprovalStageRepository = humanResourceLeaveApprovalStageRepository;
        this.humanResourceLeaveTypeRepsoitory = humanResourceLeaveTypeRepsoitory;
        this.humanResourceLeaveStageApproverRepository = humanResourceLeaveStageApproverRepository;
        this.humanResourceLeaveApplicationRepository = humanResourceLeaveApplicationRepository;
        this.humanResourceLeaveTypeApplicantStageRepository = humanResourceLeaveTypeApplicantStageRepository;
    }

    @Override
    protected Class<HumanResourceLeaveApprovalStageHistory> getEntityClass() {
        return null;
    }

    @Transactional //Wrap the entire operation in a transaction
    @Override
    public HumanResourceLeaveApprovalStageHistory create(CreateLeaveApprovalStageHistory createLeaveApprovalStageHistory) {
        log.info("Creating LeaveApprovalStageHistory for stage ID: {}, applicant ID: {}, vacant ID: {}",
                createLeaveApprovalStageHistory.getStage(),
                createLeaveApprovalStageHistory.getApplicant(),
                createLeaveApprovalStageHistory.getLeave());

        try {
            System.out.println(createLeaveApprovalStageHistory);
            // 1. Fetch Related Entities (Fail Fast)
            HumanResourceLeaveApprovalStage stage = humanResourceLeaveApprovalStageRepository.findById(createLeaveApprovalStageHistory.getStage())
                    .orElseThrow(() -> new IllegalArgumentException("Leave approval Stage does not exist"));
            HumanResourceLeaveStageApprover approver = humanResourceLeaveStageApproverRepository.findByApprover_IdAndStage_Id(createLeaveApprovalStageHistory.getApprover(), createLeaveApprovalStageHistory.getStage())
                    .orElseThrow(() -> new IllegalArgumentException("Approver is not allowed to approve this stage"));
            HumanResourceLeaveApplication applicant = humanResourceLeaveApplicationRepository.findById(createLeaveApprovalStageHistory.getApplicant())
                    .orElseThrow(() -> new IllegalArgumentException("Application does not exist"));
            HumanResourceLeaveType leave = humanResourceLeaveTypeRepsoitory.findById(createLeaveApprovalStageHistory.getLeave())
                    .orElseThrow(() -> new IllegalArgumentException("Job vacant does not exist"));

            //2. Create RecruitmentApprovalStageHistory Entity
            HumanResourceLeaveApprovalStageHistory humanResourceLeaveApprovalStageHistory = HumanResourceLeaveApprovalStageHistory.fromCommand(createLeaveApprovalStageHistory);
            humanResourceLeaveApprovalStageHistory.setStageApprover(approver);
            humanResourceLeaveApprovalStageHistory.setLeaveApprovalStage(stage);
            humanResourceLeaveApprovalStageHistory.setLeaveApplication(applicant);
            humanResourceLeaveApprovalStageHistory.setLeaveType(leave);
            humanResourceLeaveApprovalStageHistory.setComment(createLeaveApprovalStageHistory.getComment());
            humanResourceLeaveApprovalStageHistory.setOutcome(createLeaveApprovalStageHistory.getOutcome());

            //3. Handle Stage Transitions based on Outcome
            updateApplicantJobVacantStage(applicant, leave, stage, createLeaveApprovalStageHistory.getOutcome());

            //4. Save and Return
            return humanResourceLeaveApprovalStageHistoryRepository.save(humanResourceLeaveApprovalStageHistory);
//            log.info("Successfully created RecruitmentApprovalStageHistory with ID: {}", savedHistory.getId());
//            return savedHistory;


        } catch (Exception e) {
            log.error("Error creating RecruitmentApprovalStageHistory: {}", e.getMessage(), e);
            throw new RuntimeException(e.getMessage());  //Improve the exception message
        }
    }

    @Override
    public HumanResourceLeaveApprovalStageHistory update(CreateLeaveApprovalStageHistory createLeaveApprovalStageHistory) {
        return null;
    }

    private void updateApplicantJobVacantStage(HumanResourceLeaveApplication applicant, HumanResourceLeaveType leave, HumanResourceLeaveApprovalStage currentStage, ApprovalStatus outcome) {

        Optional<HumanResourceLeaveApprovalStage> nextStageOptional = humanResourceLeaveApprovalStageRepository.findFirstByPriorityGreaterThanOrderByPriorityAsc(currentStage.getPriority());
        Optional<HumanResourceLeaveApprovalStage> prevStageOptional = humanResourceLeaveApprovalStageRepository.findFirstByPriorityLessThanOrderByPriorityDesc(currentStage.getPriority());
        Optional<HumanResourceLeaveTypeApplicantStage> applicantLeaveStage = humanResourceLeaveTypeApplicantStageRepository.findFirstByApplicationAndLeave(applicant, leave);

        HumanResourceLeaveApprovalStage targetStage = currentStage;  // Default to current stage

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
        if (applicantLeaveStage.isPresent()) {
            val data = applicantLeaveStage.get();
            data.setStage(targetStage);
            humanResourceLeaveTypeApplicantStageRepository.save(data);
        } else {
            HumanResourceLeaveTypeApplicantStage newApplicationLeaveStage = new HumanResourceLeaveTypeApplicantStage();
            newApplicationLeaveStage.setApplication(applicant);
            newApplicationLeaveStage.setLeave(leave);
            newApplicationLeaveStage.setStage(targetStage);
            humanResourceLeaveTypeApplicantStageRepository.save(newApplicationLeaveStage);
        }

    }

    @Override
    public Collection<HumanResourceLeaveApprovalStageHistory> getStageHistories(Long applicantId, Long leaveId) {
        try{
            val applicant = humanResourceLeaveApplicationRepository.findById(applicantId)
                    .orElseThrow(() -> new IllegalArgumentException("Application does not exist"));

            val leave = humanResourceLeaveTypeRepsoitory.findById(leaveId)
                    .orElseThrow(() -> new IllegalArgumentException("Leave type does not exist"));

            return humanResourceLeaveApprovalStageHistoryRepository.findAllByLeaveApplicationAndLeaveType(applicant, leave);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public LeaveApplicationStageHistory getApplicationLeaveTypeStageHistories(Long applicantId, Long leaveId) {
        try{
//            System.out.print("applicant:: "+applicantId);
//            System.out.print("\n vacant:: "+applicantId);
            val leaveTypeApplicationStageHistory = new LeaveApplicationStageHistory();
            val applicantData = humanResourceLeaveApplicationRepository.findById(applicantId).orElseThrow(() -> new IllegalArgumentException("Application does not exist"));
            val leaveData = humanResourceLeaveTypeRepsoitory.findById(leaveId).orElseThrow(() -> new IllegalArgumentException("Leave does not exist"));
            val currentStage = humanResourceLeaveTypeApplicantStageRepository.findById(applicantId).orElseThrow(() -> new IllegalArgumentException("Application current stage does not exist"));
            val histories = humanResourceLeaveApprovalStageHistoryRepository.findAllByLeaveApplicationAndLeaveType(applicantData, leaveData);

//            System.out.print("\n histories:: "+histories);

            leaveTypeApplicationStageHistory.setHumanResourceLeaveTypeApplicantStage(currentStage);
            leaveTypeApplicationStageHistory.setHumanResourceLeaveApprovalStageHistoryList((List<HumanResourceLeaveApprovalStageHistory>) histories);

//            System.out.print("\n Data:: "+applicantJobVacantStageHistory);

            return leaveTypeApplicationStageHistory;
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public HumanResourceLeaveApprovalStageHistory getApplicationLeaveStageLatestHistory(Long applicantId, Long leaveId) {
        return humanResourceLeaveApprovalStageHistoryRepository.findFirstByLeaveApplication_IdAndLeaveType_IdOrderByIdDesc(applicantId,leaveId)
                .orElseThrow(() -> new IllegalArgumentException("No history set yet"));
    }
}
