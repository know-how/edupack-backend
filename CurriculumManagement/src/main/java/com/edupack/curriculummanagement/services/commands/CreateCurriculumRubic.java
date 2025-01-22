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
public class CreateCurriculumRubic {
    @JsonIgnore
    private Long id;

    private String title;
    private String description;
    private int level;
    private Long gradingCriteria;
}
