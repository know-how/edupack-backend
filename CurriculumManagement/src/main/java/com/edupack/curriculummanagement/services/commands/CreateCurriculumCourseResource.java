package com.edupack.curriculummanagement.services.commands;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

/**
 * @Author : Knowleldge Kwaramba
 * @Project : edupack-backend
 * @Package : com.edupack.curriculummanagement.services.commands
 * @DATE : 01/18/2025
 */
@Data
public class CreateCurriculumCourseResource {
    @JsonIgnore
    private Long id;

    @NotBlank(message = "Resource name should be provided")
    private String name;

    private String courseVideoLink;

    private String elibraryLink;

    private Long curriculumCourseId;
}
