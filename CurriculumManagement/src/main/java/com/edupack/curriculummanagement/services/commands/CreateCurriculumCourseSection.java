package com.edupack.curriculummanagement.services.commands;

import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.Data;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.util.List;

/**
 * @author knowhow
 * @Project IntelliJ IDEA
 * @Package com.edupack.curriculummanagement.services.commands
 * @Date 17/8/2023
 */
@Data
public class CreateCurriculumCourseSection {
    /* Created by knowhow on 17/8/2023 */

    @JsonIgnore
    private Long id;

    @NotNull(message = "Curriculum programme should be provided")
    private Long curriculumProgram;

    private Long curriculumOutcome;

    private List<Long> employee;

    @NotBlank(message = "Course section title  should be provided")
    private String title;

    @NotBlank(message = "Course section code should be provided")
    private String code;
}
 