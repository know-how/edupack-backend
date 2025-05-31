package com.edupack.Leave.context.services;

import com.edupack.Leave.context.Models.HumanResourceLeaveApplication;
import com.edupack.Leave.context.services.commands.CreateLeaveApplication;
import com.edupack.commons.jpa.commands.CreateApprovalStageHistory;
import com.edupack.commons.service.DomainService;

/**
 * @Author : Knowleldge Kwaramba
 * @Project : edupack-backend
 * @Package : com.edupack.Leave.context.services
 * @DATE : 01/24/2025
 */
public interface HumanResourceLeaveApplicationService extends DomainService<HumanResourceLeaveApplication, CreateLeaveApplication,CreateLeaveApplication> {
//    HumanResourceLeaveApplication approveLeave(CreateApprovalStageHistory createApprovalStageHistory);
}
