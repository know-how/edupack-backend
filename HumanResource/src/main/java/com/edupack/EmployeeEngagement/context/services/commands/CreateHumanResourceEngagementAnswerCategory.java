package com.edupack.EmployeeEngagement.context.services.commands;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

/**
 * @Author : Knowleldge Kwaramba
 * @Project : edupack-backend
 * @Package : com.edupack.EmployeeEngagement.context.services.commands
 * @DATE : 09/20/2025-22:17
 */
@Data
public class CreateHumanResourceEngagementAnswerCategory {
    @JsonIgnore
    private Long id;

    @NotBlank(message = "Category name is mandatory")
    private String category;
}

