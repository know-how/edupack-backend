package com.edupack.exammanagement.Models;

import com.edupack.commons.jpa.Models.BaseEntity;
import com.edupack.exammanagement.services.commands.CreateExamManagementStudentAnswer;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

/**
 * @Author : Knowleldge Kwaramba
 * @Project : edupack-backend
 * @Package : com.edupack.exammanagement.Models
 * @DATE : 06/22/2025
 */
@Entity
@Setter
@Getter
public class ExamManagementStudentAnswer extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "exam_attempt_id", nullable = false)
    private ExamManagementExamAttempt examAttempt;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "question_id", nullable = false)
    private ExamManagementQuestion question;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "selected_option_id") // Nullable for non-MCQ questions
    private ExamManagementOption selectedOption; // For Multiple Choice Questions

    @Column(columnDefinition = "TEXT")
    private String answerText; // For Short Answer/True-False questions

    private Boolean isCorrect; // Nullable, determined after grading

    private Integer marksAwarded; // Nullable, determined after grading

    public static ExamManagementStudentAnswer fromCommand(CreateExamManagementStudentAnswer createExamManagementStudentAnswer){
        if(createExamManagementStudentAnswer == null){
            return null;
        }
        ExamManagementStudentAnswer examManagementStudentAnswer = new ExamManagementStudentAnswer();
        examManagementStudentAnswer.update(createExamManagementStudentAnswer);
        return examManagementStudentAnswer;
    }

    public void update(CreateExamManagementStudentAnswer createExamManagementStudentAnswer){
        this.setAnswerText(createExamManagementStudentAnswer.getAnswerText());
    }

}
