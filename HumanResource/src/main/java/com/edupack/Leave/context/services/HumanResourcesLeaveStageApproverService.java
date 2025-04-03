package com.edupack.Leave.context.services;

import com.edupack.Leave.context.Models.HumanResourcesLeaveStageApprover;
import com.edupack.Leave.context.services.commands.CreateLeaveStageApprover;
import com.edupack.commons.service.DomainService;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * @author knowhow
 * @Project edupack-backend
 * @Package com.edupack.Leave.context.services
 * @Date 15/09/2023
 */
@Service
public interface HumanResourcesLeaveStageApproverService extends DomainService<HumanResourcesLeaveStageApprover, CreateLeaveStageApprover,CreateLeaveStageApprover> {
    List<HumanResourcesLeaveStageApprover> batchCreate(List<CreateLeaveStageApprover> approvers);
    String removeApprover(long stageId,long approver);
}
