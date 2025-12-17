package com.edupack.EmployeeEngagement.context.Models;

import com.edupack.commons.jpa.Models.BaseEntity;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

/**
 * @Author : Knowleldge Kwaramba
 * @Project : edupack-backend
 * @Package : com.edupack.EmployeeEngagement.context.Models
 * @DATE : 09/20/2025-21:06
 */
@Entity
@Setter
@Getter
public class HumanResourceEngagementSurveyResponseAnswer extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "survey_response_id")
    private HumanResourceEngagementSurveyResponse surveyResponse;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "question_id")
    private HumanResourceEngagementQuestion question;

    // For OPEN_ENDED questions
    @Column(columnDefinition = "TEXT")
    private String answerText;

    // For MULTIPLE_CHOICE questions, this links to the chosen options.
    @ManyToMany
    @JoinTable(
            name = "response_answer_option",
            joinColumns = @JoinColumn(name = "survey_response_answer_id"),
            inverseJoinColumns = @JoinColumn(name = "answer_category_option_id")
    )
    private List<HumanResourceEngagementAnswerCategoryOption> chosenOptions;
}
