package com.edupack.examinationboardmanagement.services.commands;

import com.edupack.admission.Models.AdmissionStudent;
import com.edupack.examinationboardmanagement.Models.enums.MarkType;
import com.edupack.examinationboardmanagement.Models.enums.SubmissionStatus;
import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * @Author : Knowleldge Kwaramba
 * @Project : edupack-backend
 * @Package : com.edupack.examinationboardmanagement.services.commands
 * @DATE : 06/24/2025
 */
@Data
public class CreateEBMModuleMarkSubmission {
    @JsonIgnore
    private Long id;

    @NotBlank(message = "Course/Module should be provided")
    private Long curriculumCourse;

    @ManyToOne(fetch = FetchType.LAZY)
    private Long student;

    @NotBlank(message = "Examiner should be provided")
    private Long examiner; // The teacher who submitted these marks

    @NotBlank(message = "Initial Mark should be provided")
    private Double rawMark; // The initial mark before moderation/scaling

    @NotBlank(message = "Initial Mark should be provided")
    private Double moderatedMark; // Mark after internal moderation

    @Enumerated(EnumType.STRING)
    @NotBlank(message = "Mark type should be provided")
    private MarkType markType; // COURSEWORK, EXAM, FINAL_COMBINED

    @NotBlank(message = "Submission date should be provided")
    private LocalDateTime submissionDate;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private SubmissionStatus status; // PENDING_MODERATION, MODERATED, AWAITING_BOARD, APPROVED

}
