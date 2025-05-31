package com.edupack.Leave.context.services.serviceImpl;

import com.edupack.Hr.context.Repositories.HumanResourceEmployeeRepository;
import com.edupack.Leave.context.Models.HumanResourceLeaveApplication;
import com.edupack.Leave.context.Models.HumanResourceLeaveApprovalStageHistory;
import com.edupack.Leave.context.Repositories.HumanResourceLeaveApplicationRepository;
import com.edupack.Leave.context.Repositories.HumanResourceLeaveApprovalStageHistoryRepository;
import com.edupack.Leave.context.Repositories.HumanResourceLeaveApprovalStageRepository;
import com.edupack.Leave.context.Repositories.HumanResourceLeaveTypeRepsoitory;
import com.edupack.Leave.context.services.HumanResourceLeaveApplicationService;
import com.edupack.Leave.context.services.commands.CreateLeaveApplication;
import com.edupack.commons.exceptions.InvalidRequestException;
import com.edupack.commons.jpa.commands.CreateApprovalStageHistory;
import com.edupack.commons.service.DomainServiceImpl;
import com.edupack.enums.LeaveStatus;
import lombok.val;
import org.springframework.stereotype.Service;

import java.util.Objects;

/**
 * @Author : Knowleldge Kwaramba
 * @Project : edupack-backend
 * @Package : com.edupack.Leave.context.services.serviceImpl
 * @DATE : 01/24/2025
 */
@Service
public class HumanResourceLeaveApplicationServiceImpl extends DomainServiceImpl<HumanResourceLeaveApplication, CreateLeaveApplication,CreateLeaveApplication> implements
        HumanResourceLeaveApplicationService {
    private final HumanResourceLeaveApplicationRepository humanResourceLeaveApplicationRepository;
    private final HumanResourceEmployeeRepository employeeRepository;
    private final HumanResourceLeaveTypeRepsoitory humanResourceLeaveTypeRepsoitory;
    private final HumanResourceLeaveApprovalStageRepository leaveApprovalStageRepository;
    private final HumanResourceLeaveApprovalStageHistoryRepository humanResourceLeaveApprovalStageHistoryRepository;

    public HumanResourceLeaveApplicationServiceImpl(HumanResourceLeaveApplicationRepository humanResourceLeaveApplicationRepository, HumanResourceEmployeeRepository employeeRepository, HumanResourceLeaveTypeRepsoitory humanResourceLeaveTypeRepsoitory, HumanResourceLeaveApprovalStageRepository leaveApprovalStageRepository, HumanResourceLeaveApprovalStageHistoryRepository humanResourceLeaveApprovalStageHistoryRepository) {
        super(humanResourceLeaveApplicationRepository);
        this.humanResourceLeaveApplicationRepository = humanResourceLeaveApplicationRepository;
        this.employeeRepository = employeeRepository;
        this.humanResourceLeaveTypeRepsoitory = humanResourceLeaveTypeRepsoitory;
        this.leaveApprovalStageRepository = leaveApprovalStageRepository;
        this.humanResourceLeaveApprovalStageHistoryRepository = humanResourceLeaveApprovalStageHistoryRepository;
    }

    @Override
    protected Class<HumanResourceLeaveApplication> getEntityClass() {
        return null;
    }

    @Override
    public HumanResourceLeaveApplication create(CreateLeaveApplication createLeaveApplication) {
        try{
            val employee = employeeRepository.findById(createLeaveApplication.getEmployee())
                    .orElseThrow(()->new InvalidRequestException("Employee not found"));
            val leaveType = humanResourceLeaveTypeRepsoitory.findById(createLeaveApplication.getLeaveType())
                    .orElseThrow(()->new InvalidRequestException("Leave type not found"));
            val firstStage = leaveApprovalStageRepository.min();
            val stage = leaveApprovalStageRepository.findByPriority(firstStage)
                    .orElseThrow(() -> new InvalidRequestException("stage not found"));
            val leaveApplication = HumanResourceLeaveApplication.fromCommand(createLeaveApplication);
            leaveApplication.setEmployee(employee);
            leaveApplication.setLeaveType(leaveType);
            return humanResourceLeaveApplicationRepository.save(leaveApplication);

        } catch (RuntimeException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public HumanResourceLeaveApplication update(CreateLeaveApplication createLeaveApplication) {
        try{
            val employee = employeeRepository.findById(createLeaveApplication.getEmployee())
                    .orElseThrow(()->new InvalidRequestException("Employee not found"));
            val leaveType = humanResourceLeaveTypeRepsoitory.findById(createLeaveApplication.getLeaveType())
                    .orElseThrow(()->new InvalidRequestException("Leave type not found"));
            val leaveApplication = findById(createLeaveApplication.getId());
            leaveApplication.setEmployee(employee);
            leaveApplication.setLeaveType(leaveType);
            leaveApplication.update(createLeaveApplication);
            return humanResourceLeaveApplicationRepository.save(leaveApplication);

        } catch (RuntimeException e) {
            throw new RuntimeException(e);
        }
    }

//    @Override
//    public HumanResourceLeaveApplication approveLeave(CreateApprovalStageHistory createApprovalStageHistory) {
//        try {
//            HumanResourceLeaveApplication leaveApplication = findById(createApprovalStageHistory.getId());
//             val prevStage = leaveApplication.getStage().getPriority()  - 1;
//            val newStage = leaveApplication.getStage().getPriority() + 1;
//            val lastStage = leaveApprovalStageRepository.max();
//
//            val nextStage = leaveApprovalStageRepository.findByPriority(newStage);
//            nextStage.ifPresent(leaveApplication::setStage);
//
//            if (Objects.equals(lastStage, leaveApplication.getStage().getPriority())) {
//                leaveApplication.setStatus(LeaveStatus.APPROVED);
//            }
//
//            val approvalHistory = new HumanResourceLeaveApprovalStageHistory();
//
//            approvalHistory.setLeaveApplication(leaveApplication);
//            approvalHistory.setLeaveApprovalStage(leaveApplication.getStage());
//            approvalHistory.setOutcomeStatus(createApprovalStageHistory.getOutcome());
//            humanResourceLeaveApprovalStageHistoryRepository.save(approvalHistory);
//
//
//            leaveApplication.setStatus(LeaveStatus.APPROVED);
//            return humanResourceLeaveApplicationRepository.save(leaveApplication);
//        } catch (RuntimeException e) {
//            throw new RuntimeException(e);
//        }
//    }
}
