package com.edupack.exammanagement.services;

import com.edupack.commons.service.DomainService;
import com.edupack.exammanagement.Models.ExamManagementExamAttempt;
import com.edupack.exammanagement.services.commands.CreateExamManagementExamAttempt;

/**
 * @Author : Knowleldge Kwaramba
 * @Project : edupack-backend
 * @Package : com.edupack.exammanagement.services
 * @DATE : 06/25/2025
 */
public interface ExamManagementExamAttemptService extends DomainService<ExamManagementExamAttempt, CreateExamManagementExamAttempt,CreateExamManagementExamAttempt> {
}
