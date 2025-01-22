package com.edupack.curriculummanagement.services.commands;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

import java.util.List;

/**
 * @Author : Knowleldge Kwaramba
 * @Project : edupack-backend
 * @Package : com.edupack.curriculummanagement.services.commands
 * @DATE : 01/18/2025
 */
@Data
public class CreateCurriculumGradingCriteria {
    @JsonIgnore
    private Long id;

    @NotBlank(message = "Title should be provided")
    private String title;

    private String description;

    private Integer weight;

    private List<Long> rubics;
}
