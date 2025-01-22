package com.edupack.curriculummanagement.services.commands;

import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.Data;

import jakarta.validation.constraints.NotBlank;

/**
 * @author knowhow
 * @Project IntelliJ IDEA
 * @Package com.edupack.curriculummanagement.services.commands
 * @Date 17/8/2023
 */
@Data
public class CreateCurriculumCourse {
    /* Created by knowhow on 17/8/2023 */

    @JsonIgnore
    private Long id;

    @NotBlank(message = "Curriculum programme should be proovided")
    private Long curriculumProgram;

    @NotBlank(message = "Curriculum outcome should be proovided")
    private Long curriculumOutcome;

    @NotBlank(message = "Curriculum instructor should be proovided")
    private Long instructor;

    @NotBlank(message = "Curriculum title should be proovided")
    private String title;

    @NotBlank(message = "Curriculum code should be proovided")
    private String code;

    @NotBlank(message = "Curriculum description should be proovided")
    private String description;

    @NotBlank(message = "Curriculum syllabus should be proovided")
    private String syllabus;
}
 