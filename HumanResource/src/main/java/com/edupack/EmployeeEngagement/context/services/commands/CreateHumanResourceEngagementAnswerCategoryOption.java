package com.edupack.EmployeeEngagement.context.services.commands;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * @Author : Knowleldge Kwaramba
 * @Project : edupack-backend
 * @Package : com.edupack.EmployeeEngagement.context.services.commands
 * @DATE : 09/20/2025-22:22
 */
@Data
public class CreateHumanResourceEngagementAnswerCategoryOption {
    @JsonIgnore
    private Long id;

    @NotBlank(message = "Option text is mandatory")
    private String option;

    @NotNull(message = "Weight is mandatory")
    private Integer weight;

    private Long answerCategoryId;
}
