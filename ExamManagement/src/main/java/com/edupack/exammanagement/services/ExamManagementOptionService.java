package com.edupack.exammanagement.services;

import com.edupack.commons.service.DomainService;
import com.edupack.exammanagement.Models.ExamManagementOption;
import com.edupack.exammanagement.services.commands.CreateExamManagementOption;

/**
 * @Author : Knowleldge Kwaramba
 * @Project : edupack-backend
 * @Package : com.edupack.exammanagement.services
 * @DATE : 06/25/2025
 */
public interface ExamManagementOptionService extends DomainService<ExamManagementOption, CreateExamManagementOption, CreateExamManagementOption> {
}
