package com.edupack.EmployeeEngagement.context.Models;

import com.edupack.EmployeeEngagement.context.services.commands.CreateHumanResourceEngagementAnswerCategoryOption;
import com.edupack.commons.jpa.Models.BaseEntity;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;

/**
 * @Author : Knowleldge Kwaramba
 * @Project : edupack-backend
 * @Package : com.edupack.EmployeeEngagement.context.Models
 * @DATE : 09/20/2025-20:46
 */
@Entity
@Setter
@Getter
public class HumanResourceEngagementAnswerCategoryOption extends BaseEntity {
    private String option; // e.g., "Strongly Agree"
    private int weight; // e.g., 5

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "answer_category_id")
    private HumanResourceEngagementAnswerCategory category;

    public static HumanResourceEngagementAnswerCategoryOption fromCommand(CreateHumanResourceEngagementAnswerCategoryOption createCommand) {
        if (createCommand == null) {
            return null;
        }

        HumanResourceEngagementAnswerCategoryOption answerCategoryOption = new HumanResourceEngagementAnswerCategoryOption();
        answerCategoryOption.update(createCommand);
        return answerCategoryOption;
    }

    public void update(CreateHumanResourceEngagementAnswerCategoryOption createCommand) {
        this.setOption(createCommand.getOption());
        this.setWeight(createCommand.getWeight());
    }
}
