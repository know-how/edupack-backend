package com.edupack.exammanagement.services.serviceImpl;

import com.edupack.commons.service.DomainServiceImpl;
import com.edupack.exammanagement.Models.ExamManagementStudentAnswer;
import com.edupack.exammanagement.Repositories.ExamManagementExamAttemptRepository;
import com.edupack.exammanagement.Repositories.ExamManagementOptionRepository;
import com.edupack.exammanagement.Repositories.ExamManagementQuestionRepository;
import com.edupack.exammanagement.Repositories.ExamManagementStudentAnswerRepository;
import com.edupack.exammanagement.services.ExamManagementStudentAnswerService;
import com.edupack.exammanagement.services.commands.CreateExamManagementStudentAnswer;
import lombok.val;
import org.springframework.stereotype.Service;

/**
 * @Author : Knowleldge Kwaramba
 * @Project : edupack-backend
 * @Package : com.edupack.exammanagement.services.serviceImpl
 * @DATE : 06/25/2025
 */
@Service
public class ExamManagementStudentAnswerServiceImpl extends DomainServiceImpl<ExamManagementStudentAnswer, CreateExamManagementStudentAnswer,CreateExamManagementStudentAnswer> implements
        ExamManagementStudentAnswerService {
    private final ExamManagementStudentAnswerRepository examManagementStudentAnswerRepository;
    private final ExamManagementExamAttemptRepository  examManagementExamAttemptRepository;
    private final ExamManagementQuestionRepository  examManagementQuestionRepository;
    private final ExamManagementOptionRepository examManagementOptionRepository;

    public ExamManagementStudentAnswerServiceImpl(ExamManagementStudentAnswerRepository examManagementStudentAnswerRepository, ExamManagementExamAttemptRepository examManagementExamAttemptRepository, ExamManagementQuestionRepository examManagementQuestionRepository, ExamManagementOptionRepository examManagementOptionRepository) {
        super(examManagementStudentAnswerRepository);
        this.examManagementStudentAnswerRepository = examManagementStudentAnswerRepository;
        this.examManagementExamAttemptRepository = examManagementExamAttemptRepository;
        this.examManagementQuestionRepository = examManagementQuestionRepository;
        this.examManagementOptionRepository = examManagementOptionRepository;
    }

    @Override
    protected Class<ExamManagementStudentAnswer> getEntityClass() {
        return null;
    }

    @Override
    public ExamManagementStudentAnswer create(CreateExamManagementStudentAnswer createExamManagementStudentAnswer) {
        try{
//            val attem
            val examManagementStudentAnswer = ExamManagementStudentAnswer.fromCommand(createExamManagementStudentAnswer);
            return null;

        } catch (RuntimeException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public ExamManagementStudentAnswer update(CreateExamManagementStudentAnswer createExamManagementStudentAnswer) {
        return null;
    }
}
