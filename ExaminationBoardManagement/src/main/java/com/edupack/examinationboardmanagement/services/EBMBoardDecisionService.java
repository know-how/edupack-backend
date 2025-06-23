package com.edupack.examinationboardmanagement.services;

import com.edupack.commons.service.DomainService;
import com.edupack.examinationboardmanagement.Models.EBMBoardDecision;
import com.edupack.examinationboardmanagement.services.commands.CreateEBMBoardDecision;

/**
 * @Author : Knowleldge Kwaramba
 * @Project : edupack-backend
 * @Package : com.edupack.examinationboardmanagement.services
 * @DATE : 06/22/2025
 */
public interface EBMBoardDecisionService extends DomainService<EBMBoardDecision, CreateEBMBoardDecision,CreateEBMBoardDecision> {
}
