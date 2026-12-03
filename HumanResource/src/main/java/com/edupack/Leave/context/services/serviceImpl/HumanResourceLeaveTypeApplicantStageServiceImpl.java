package com.edupack.Leave.context.services.serviceImpl;

import com.edupack.Leave.context.Models.HumanResourceLeaveTypeApplicantStage;
import com.edupack.Leave.context.Repositories.HumanResourceLeaveApplicationRepository;
import com.edupack.Leave.context.Repositories.HumanResourceLeaveApprovalStageRepository;
import com.edupack.Leave.context.Repositories.HumanResourceLeaveTypeApplicantStageRepository;
import com.edupack.Leave.context.Repositories.HumanResourceLeaveTypeRepository;
import com.edupack.Leave.context.services.HumanResourceLeaveTypeApplicantStageService;
import com.edupack.Leave.context.services.commands.CreateLeaveTypeApplicantStage;
import com.edupack.commons.exceptions.InvalidRequestException;
import com.edupack.commons.service.DomainServiceImpl;
import lombok.val;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

/**
 * @Author : Knowleldge Kwaramba
 * @Project : edupack-backend
 * @Package : com.edupack.Leave.context.services.serviceImpl
 * @DATE : 05/27/2025
 */
@Service
@Slf4j
public class HumanResourceLeaveTypeApplicantStageServiceImpl extends DomainServiceImpl<HumanResourceLeaveTypeApplicantStage, CreateLeaveTypeApplicantStage,CreateLeaveTypeApplicantStage> implements
        HumanResourceLeaveTypeApplicantStageService {

    private final HumanResourceLeaveTypeApplicantStageRepository humanResourceLeaveTypeApplicantStageRepository;
    private final HumanResourceLeaveApprovalStageRepository approvalStageRepository;
    private final HumanResourceLeaveApplicationRepository applicationRepository;
    private final HumanResourceLeaveTypeRepository humanResourceLeaveTypeRepository;

    public HumanResourceLeaveTypeApplicantStageServiceImpl(HumanResourceLeaveTypeApplicantStageRepository humanResourceLeaveTypeApplicantStageRepository,
                                                           HumanResourceLeaveApprovalStageRepository approvalStageRepository,
                                                           HumanResourceLeaveApplicationRepository applicationRepository,
                                                           HumanResourceLeaveTypeRepository humanResourceLeaveTypeRepository) {
        super(humanResourceLeaveTypeApplicantStageRepository);
        this.humanResourceLeaveTypeApplicantStageRepository = humanResourceLeaveTypeApplicantStageRepository;
        this.approvalStageRepository = approvalStageRepository;
        this.applicationRepository = applicationRepository;
        this.humanResourceLeaveTypeRepository = humanResourceLeaveTypeRepository;
    }

    @Override
    protected Class<HumanResourceLeaveTypeApplicantStage> getEntityClass() {
        return HumanResourceLeaveTypeApplicantStage.class;
    }

    @Override
    public HumanResourceLeaveTypeApplicantStage create(CreateLeaveTypeApplicantStage createLeaveTypeApplicantStage) {
        try {
            val stage = approvalStageRepository.findById(createLeaveTypeApplicantStage.getStage())
                    .orElseThrow(() -> new InvalidRequestException("Approval stage not found"));
            val application = applicationRepository.findById(createLeaveTypeApplicantStage.getApplicantDetail())
                    .orElseThrow(() -> new InvalidRequestException("Application not found"));
            val leaveType = humanResourceLeaveTypeRepository.findById(createLeaveTypeApplicantStage.getLeave())
                    .orElseThrow(() -> new InvalidRequestException("Leave type not found"));
            val entity = HumanResourceLeaveTypeApplicantStage.fromCommand(createLeaveTypeApplicantStage);
            entity.setStage(stage);
            entity.setApplication(application);
            entity.setLeave(leaveType);
            return humanResourceLeaveTypeApplicantStageRepository.save(entity);
        } catch (RuntimeException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public HumanResourceLeaveTypeApplicantStage update(CreateLeaveTypeApplicantStage createLeaveTypeApplicantStage) {
        try {
            val stage = approvalStageRepository.findById(createLeaveTypeApplicantStage.getStage())
                    .orElseThrow(() -> new InvalidRequestException("Approval stage not found"));
            val application = applicationRepository.findById(createLeaveTypeApplicantStage.getApplicantDetail())
                    .orElseThrow(() -> new InvalidRequestException("Application not found"));
            val leaveType = humanResourceLeaveTypeRepository.findById(createLeaveTypeApplicantStage.getLeave())
                    .orElseThrow(() -> new InvalidRequestException("Leave type not found"));
            val entity = findById(createLeaveTypeApplicantStage.getId());
            entity.setStage(stage);
            entity.setApplication(application);
            entity.setLeave(leaveType);
            entity.update(createLeaveTypeApplicantStage);
            return humanResourceLeaveTypeApplicantStageRepository.save(entity);
        } catch (RuntimeException e) {
            throw new RuntimeException(e);
        }
    }
}
