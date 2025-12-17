package com.edupack.EmployeeEngagement.context.services.commands;

import com.edupack.EmployeeEngagement.context.Models.enums.QuestionType;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @Author : Knowleldge Kwaramba
 * @Project : edupack-backend
 * @Package : com.edupack.EmployeeEngagement.context.services.commands
 * @DATE : 11/24/2025
 */
@Data
@NoArgsConstructor
public class CreateHumanResourceEngagementBatchQuestionSaveDTO {

    private Long id; // IMPORTANT: No @JsonIgnore. Can be null for new questions.

    private String question; // Matches 'question' field from your existing DTO

    @Enumerated(EnumType.STRING)
    private QuestionType type;

    private Long sectionId;

    private Long answerCategoryId;

    private boolean isRequired;
}
