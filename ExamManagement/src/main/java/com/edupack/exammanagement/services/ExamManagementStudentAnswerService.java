package com.edupack.exammanagement.services;

import com.edupack.commons.service.DomainService;
import com.edupack.exammanagement.Models.ExamManagementStudentAnswer;
import com.edupack.exammanagement.services.commands.CreateExamManagementStudentAnswer;

/**
 * @Author : Knowleldge Kwaramba
 * @Project : edupack-backend
 * @Package : com.edupack.exammanagement.services
 * @DATE : 06/25/2025
 */
public interface ExamManagementStudentAnswerService extends DomainService<ExamManagementStudentAnswer, CreateExamManagementStudentAnswer,CreateExamManagementStudentAnswer> {
}
