package com.edupack.Leave.context.services;

import com.edupack.Leave.context.Models.HumanResourceLeaveApprovalStage;
import com.edupack.commons.jpa.commands.CreateStage;
import com.edupack.commons.service.DomainService;

import java.util.Arrays;
import java.util.List;

/**
 * @author knowhow
 * @Project edupack-backend
 * @Package com.edupack.Leave.context.services.serviceImpl
 * @Date 15/09/2023
 */
public interface HumanResourceLeaveApprovalStageService extends DomainService<HumanResourceLeaveApprovalStage, CreateStage,CreateStage> {
    Integer findMinimum();

    HumanResourceLeaveApprovalStage findByPriority(int priority);

    Integer findMax();

    HumanResourceLeaveApprovalStage setPriorities(List<Arrays> priority);
}
