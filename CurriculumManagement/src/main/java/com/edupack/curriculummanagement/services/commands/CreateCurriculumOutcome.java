package com.edupack.curriculummanagement.services.commands;

import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.Data;

/**
 * @Author : Knowleldge Kwaramba
 * @Project : edupack-backend
 * @Package : com.edupack.curriculummanagement.services.commands
 * @DATE : 01/18/2025
 */
@Data
public class CreateCurriculumOutcome {
    @JsonIgnore
    private Long id;

    private String title;
    private String description;
    private String level;
    private String assessmentMethod;
    private Long category;
    private Long gradingCriteria;
}
