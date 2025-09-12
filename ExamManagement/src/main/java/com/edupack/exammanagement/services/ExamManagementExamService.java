package com.edupack.exammanagement.services;

import com.edupack.commons.service.DomainService;
import com.edupack.exammanagement.Models.ExamManagementExam;
import com.edupack.exammanagement.services.commands.CreateExamManagementExam;

/**
 * @Author : Knowleldge Kwaramba
 * @Project : edupack-backend
 * @Package : com.edupack.exammanagement.services
 * @DATE : 06/25/2025
 */
public interface ExamManagementExamService extends DomainService<ExamManagementExam, CreateExamManagementExam,CreateExamManagementExam> {
}
