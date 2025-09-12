package com.edupack.exammanagement.Models;

import com.edupack.commons.jpa.Models.BaseEntity;
import com.edupack.exammanagement.Models.enums.QuestionType;
import com.edupack.exammanagement.services.commands.CreateExamManagementQuestion;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.util.HashSet;
import java.util.Set;

/**
 * @Author : Knowleldge Kwaramba
 * @Project : edupack-backend
 * @Package : com.edupack.exammanagement.Models
 * @DATE : 06/22/2025
 */
@Entity
@Setter
@Getter
public class ExamManagementQuestion extends BaseEntity {

    @Column(nullable = false, columnDefinition = "TEXT")
    private String questionText;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private QuestionType questionType; // MULTIPLE_CHOICE, TRUE_FALSE, SHORT_ANSWER

    @Column(nullable = false)
    private Integer marks;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "exam_id", nullable = false)
    private ExamManagementExam exam;

    // One-to-many with options (for MCQs)
    @OneToMany(mappedBy = "question", cascade = CascadeType.ALL, orphanRemoval = true)
    private Set<ExamManagementOption> options = new HashSet<>();

    public static ExamManagementQuestion fromCommand(CreateExamManagementQuestion createExamManagementQuestion){
        if(createExamManagementQuestion == null){
            return null;
        }
        ExamManagementQuestion examManagementQuestion = new ExamManagementQuestion();
        examManagementQuestion.update(createExamManagementQuestion);
        return examManagementQuestion;
    }

    public void update(CreateExamManagementQuestion createExamManagementQuestion){
        this.setQuestionText(createExamManagementQuestion.getQuestionText());
        this.setQuestionType(createExamManagementQuestion.getQuestionType());
        this.setMarks(createExamManagementQuestion.getMarks());
    }
}
