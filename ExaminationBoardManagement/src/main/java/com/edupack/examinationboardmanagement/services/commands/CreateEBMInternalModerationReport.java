package com.edupack.examinationboardmanagement.services.commands;

import com.edupack.curriculummanagement.Models.CurriculumCourse;
import com.edupack.examinationboardmanagement.Models.enums.ReportStatus;
import com.edupack.usermanager.user.model.User;
import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * @Author : Knowleldge Kwaramba
 * @Project : edupack-backend
 * @Package : com.edupack.examinationboardmanagement.services.commands
 * @DATE : 06/22/2025
 */
@Data
public class CreateEBMInternalModerationReport {
    @JsonIgnore
    private Long id;

    @NotBlank(message = "Course/Module should be provided")
    private Long curriculumCourse;

    @NotBlank(message = "Moderator should be provided")
    private Long moderator;

    private String comments;

    private Boolean adjustmentsRecommended;

    private String adjustmentDetails;

    private LocalDateTime reportDate;

    @Enumerated(EnumType.STRING)
    private ReportStatus status;
}
