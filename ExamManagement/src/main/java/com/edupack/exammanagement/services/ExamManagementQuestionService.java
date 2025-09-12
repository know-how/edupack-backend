package com.edupack.exammanagement.services;

import com.edupack.commons.service.DomainService;
import com.edupack.exammanagement.Models.ExamManagementQuestion;
import com.edupack.exammanagement.services.commands.CreateExamManagementQuestion;

/**
 * @Author : Knowleldge Kwaramba
 * @Project : edupack-backend
 * @Package : com.edupack.exammanagement.services
 * @DATE : 06/25/2025
 */
public interface ExamManagementQuestionService extends DomainService<ExamManagementQuestion, CreateExamManagementQuestion,CreateExamManagementQuestion> {
}
