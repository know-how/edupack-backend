package com.edupack.EmployeeEngagement.context.services.commands;

import com.edupack.EmployeeEngagement.context.Models.enums.SurveyType;
import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * @Author : Knowleldge Kwaramba
 * @Project : edupack-backend
 * @Package : com.edupack.EmployeeEngagement.context.services.commands
 * @DATE : 09/20/2025-22:13
 */
@Data
public class CreateHumanResourceEngagementSurvey {
    @JsonIgnore
    private Long id;

    @NotBlank(message = "Title is mandatory")
    private String title;

    @NotBlank(message = "Description is mandatory")
    private String description;

    @NotBlank(message = "Start date is mandatory")
    private LocalDateTime startDate;

    @NotBlank(message = "End date is mandatory")
    private LocalDateTime endDate;

    @NotNull(message = "Survey type is mandatory")
    @Enumerated(EnumType.STRING)
    private SurveyType type;
}

