package com.edupack.Leave.context.services;

import com.edupack.Leave.context.Models.HumanResourceLeaveApprovalStage;
import com.edupack.commons.jpa.commands.CreateStage;
import com.edupack.commons.service.DomainService;
import org.springframework.stereotype.Service;

/**
 * @author knowhow
 * @Project edupack-backend
 * @Package com.edupack.Leave.context.services.serviceImpl
 * @Date 15/09/2023
 */
@Service
public interface HumanResourceLeaveApprovalStageService extends DomainService<HumanResourceLeaveApprovalStage, CreateStage,CreateStage> {
}
