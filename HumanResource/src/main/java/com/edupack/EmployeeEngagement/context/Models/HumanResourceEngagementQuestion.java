package com.edupack.EmployeeEngagement.context.Models;

import com.edupack.EmployeeEngagement.context.Models.enums.QuestionType;
import com.edupack.EmployeeEngagement.context.services.commands.CreateHumanResourceEngagementQuestion;
import com.edupack.commons.jpa.Models.BaseEntity;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

/**
 * @Author : Knowleldge Kwaramba
 * @Project : edupack-backend
 * @Package : com.edupack.EmployeeEngagement.context.Models
 * @DATE : 09/20/2025-17:18
 */
@Entity
@Setter
@Getter
public class HumanResourceEngagementQuestion extends BaseEntity {
    @Column(columnDefinition = "TEXT")
    private String question;

    @Enumerated(EnumType.STRING)
    private QuestionType type;

    private boolean isRequired;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "section_id")
    private HumanResourceEngagementSection section;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "answer_category_id")
    private HumanResourceEngagementAnswerCategory answerCategory; // Link to predefined answers

    public static HumanResourceEngagementQuestion fromCommand(CreateHumanResourceEngagementQuestion createHumanResourceEngagementQuestion) {
        if (createHumanResourceEngagementQuestion == null) {
            return null;
        }

        HumanResourceEngagementQuestion question = new HumanResourceEngagementQuestion();
        question.update(createHumanResourceEngagementQuestion);
        return question;
    }

    public void update(CreateHumanResourceEngagementQuestion createHumanResourceEngagementQuestion) {
        this.setQuestion(createHumanResourceEngagementQuestion.getQuestion());
        this.setType(createHumanResourceEngagementQuestion.getType());
        this.setRequired(createHumanResourceEngagementQuestion.isRequired());
    }
}
