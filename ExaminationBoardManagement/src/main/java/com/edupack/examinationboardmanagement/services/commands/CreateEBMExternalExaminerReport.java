package com.edupack.examinationboardmanagement.services.commands;

import com.edupack.curriculummanagement.Models.CurriculumCourse;
import com.edupack.examinationboardmanagement.Models.EBMExternalExaminer;
import com.edupack.examinationboardmanagement.Models.enums.ExternalExaminerReportStatus;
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
public class CreateEBMExternalExaminerReport {
    @JsonIgnore
    private Long id;

    @NotBlank(message = "External Examiner should be provided")
    private Long ebmExternalExaminer;

    @NotBlank(message = "Course/Module should be provided")
    private Long curriculumCourse;

    @NotBlank(message = "Report content should be provided")
    private String reportContent;

    @NotBlank(message = "submission Date should be provided")
    private LocalDateTime submissionDate;

    @Enumerated(EnumType.STRING)
    private ExternalExaminerReportStatus status;

    private LocalDateTime acknowledgementDate;
}
