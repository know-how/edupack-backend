package com.edupack.Recruitment.context.services.commands;

import com.edupack.enums.Priority;
import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.Data;

import jakarta.validation.constraints.NotBlank;

/**
 * @author knowhow
 * @Project IntelliJ IDEA
 * @Package com.edupack.Recruitment.context.com.edupack.projects.services.commands
 * @Date 5/3/2023
 */
@Data
public class CreateInterview {
    /* Created by knowhow on 5/3/2023 */

    @JsonIgnore
    private Long id;

    @NotBlank(message="Personality score should be provided")
    private Integer personalityScore;

    @NotBlank(message="Appearance score should be provided")
    private Integer appearanceScore;

    @NotBlank(message="Confidence score should be provided")
    private Integer confidenceScore;

    @NotBlank(message="Knowledge score should be provided")
    private Integer knowledgeScore;

    @NotBlank(message="Notes score should be provided")
    private String notes;

    @NotBlank(message="priority score should be provided")
    private Priority priority;

    @NotBlank(message="priority score should be provided")
    private Long employee;

    private long applicant;
    private long selectedVacancyId;
}
 