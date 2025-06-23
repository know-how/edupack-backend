package com.edupack.examinationboardmanagement.services;

import com.edupack.commons.service.DomainService;
import com.edupack.examinationboardmanagement.Models.EBMInternalModerationReport;
import com.edupack.examinationboardmanagement.services.commands.CreateEBMInternalModerationReport;

/**
 * @Author : Knowleldge Kwaramba
 * @Project : edupack-backend
 * @Package : com.edupack.examinationboardmanagement.services
 * @DATE : 06/22/2025
 */
public interface EBMInternalModerationReportService extends DomainService<EBMInternalModerationReport,CreateEBMInternalModerationReport, CreateEBMInternalModerationReport> {
}
