package com.edupack.Leave.context.services.serviceImpl;

import com.edupack.Hr.context.services.HumanResourceEmployeeService;
import com.edupack.Leave.context.Models.HumanResourcesLeaveStageApprover;
import com.edupack.Leave.context.Repositories.HumanResourcesLeaveStageApproverRepository;
import com.edupack.Leave.context.services.HumanResourceLeaveApprovalStageService;
import com.edupack.Leave.context.services.HumanResourcesLeaveStageApproverService;
import com.edupack.Leave.context.services.commands.CreateLeaveStageApprover;
import com.edupack.commons.exceptions.InvalidRequestException;
import com.edupack.commons.service.DomainServiceImpl;
import lombok.extern.slf4j.Slf4j;
import lombok.val;
import org.springframework.stereotype.Service;

/**
 * @author knowhow
 * @Project edupack-backend
 * @Package com.edupack.Leave.context.services.serviceImpl
 * @Date 15/09/2023
 */
@Service
@Slf4j
public class HumanResourcesLeaveStageApproverServiceImpl extends DomainServiceImpl<HumanResourcesLeaveStageApprover, CreateLeaveStageApprover,CreateLeaveStageApprover> implements
        HumanResourcesLeaveStageApproverService {

    private final HumanResourcesLeaveStageApproverRepository humanResourcesLeaveStageApproverRepository;

    private final HumanResourceLeaveApprovalStageService humanResourceLeaveApprovalStageService;
    private  final HumanResourceEmployeeService humanResourceEmployeeService;
    public HumanResourcesLeaveStageApproverServiceImpl(HumanResourcesLeaveStageApproverRepository humanResourcesLeaveStageApproverRepository, HumanResourceLeaveApprovalStageService humanResourceLeaveApprovalStageService, HumanResourceEmployeeService humanResourceEmployeeService) {
        super(humanResourcesLeaveStageApproverRepository);
        this.humanResourcesLeaveStageApproverRepository = humanResourcesLeaveStageApproverRepository;
        this.humanResourceLeaveApprovalStageService = humanResourceLeaveApprovalStageService;
        this.humanResourceEmployeeService = humanResourceEmployeeService;
    }

    @Override
    public HumanResourcesLeaveStageApprover create(CreateLeaveStageApprover createLeaveStageApprover) {
        try{
            val approver = humanResourceEmployeeService.findById(createLeaveStageApprover.getApprover());
            val stage = humanResourceLeaveApprovalStageService.findById(createLeaveStageApprover.getStage());
            HumanResourcesLeaveStageApprover humanResourcesLeaveStageApprover =new HumanResourcesLeaveStageApprover();
            humanResourcesLeaveStageApprover.setApprover(approver);
            humanResourcesLeaveStageApprover.setStage(stage);
            return humanResourcesLeaveStageApproverRepository.save(humanResourcesLeaveStageApprover);
        }catch (Exception ex) {
            log.error("### Error message : {}", ex.getMessage());
            log.error("### Error : ", ex);
            throw new InvalidRequestException("Error creating record "+ ex);
        }
    }

    @Override
    public HumanResourcesLeaveStageApprover update(CreateLeaveStageApprover createLeaveStageApprover) {
        return null;
    }

    @Override
    protected Class<HumanResourcesLeaveStageApprover> getEntityClass() {
        return null;
    }
}
