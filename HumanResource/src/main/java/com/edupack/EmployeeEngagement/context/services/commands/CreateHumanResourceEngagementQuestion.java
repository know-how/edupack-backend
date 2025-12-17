package com.edupack.EmployeeEngagement.context.services.commands;

import com.edupack.EmployeeEngagement.context.Models.enums.QuestionType;
import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * @Author : Knowleldge Kwaramba
 * @Project : edupack-backend
 * @Package : com.edupack.EmployeeEngagement.context.services.commands
 * @DATE : 09/20/2025-22:08
 */
@Data
public class CreateHumanResourceEngagementQuestion {
    @JsonIgnore
    private Long id;

    @NotBlank(message = "Question text is mandatory")
    private String question;

    @NotNull(message = "Question type is mandatory")
    @Enumerated(EnumType.STRING)
    private QuestionType type;

    @NotNull(message = "Section is required")
    private Long sectionId;

    @NotNull(message = "Answer category is required")
    private Long answerCategoryId;

    private boolean isRequired;
}
