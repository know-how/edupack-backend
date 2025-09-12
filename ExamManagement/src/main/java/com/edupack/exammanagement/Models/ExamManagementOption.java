package com.edupack.exammanagement.Models;

import com.edupack.commons.jpa.Models.BaseEntity;
import com.edupack.exammanagement.services.commands.CreateExamManagementOption;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import org.aspectj.weaver.patterns.TypePatternQuestions;

/**
 * @Author : Knowleldge Kwaramba
 * @Project : edupack-backend
 * @Package : com.edupack.exammanagement.Models
 * @DATE : 06/22/2025
 */
@Entity
@Getter
@Setter
public class ExamManagementOption extends BaseEntity {

    @Column(nullable = false)
    private String optionText;

    @Column(nullable = false)
    private boolean isCorrect;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "question_id", nullable = false)
    private ExamManagementQuestion question;

    public static ExamManagementOption fromCommand(CreateExamManagementOption createExamManagementOption){
        if(createExamManagementOption == null){
            return null;
        }
        ExamManagementOption examManagementOption = new ExamManagementOption();
        examManagementOption.update(createExamManagementOption);
        return examManagementOption;
    }

    public void update(CreateExamManagementOption createExamManagementOption){
        this.setOptionText(createExamManagementOption.getOptionText());
        this.setCorrect(createExamManagementOption.isCorrect());
    }
}
