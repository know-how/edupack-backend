package com.edupack.examinationboardmanagement.services;

import com.edupack.commons.service.DomainService;
import com.edupack.examinationboardmanagement.Models.EBMModuleMarkSubmission;
import com.edupack.examinationboardmanagement.services.commands.CreateEBMModuleMarkSubmission;

/**
 * @Author : Knowleldge Kwaramba
 * @Project : edupack-backend
 * @Package : com.edupack.examinationboardmanagement.services
 * @DATE : 06/24/2025
 */
public interface EBMModuleMarkSubmissionService extends DomainService<EBMModuleMarkSubmission,CreateEBMModuleMarkSubmission, CreateEBMModuleMarkSubmission> {
}
