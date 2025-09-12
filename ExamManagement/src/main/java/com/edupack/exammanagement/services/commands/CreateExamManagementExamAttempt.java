package com.edupack.exammanagement.services.commands;

import com.edupack.admission.Models.AdmissionStudent;
import com.edupack.exammanagement.Models.ExamManagementExam;
import com.edupack.exammanagement.Models.enums.ExamAttemptStatus;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * @Author : Knowleldge Kwaramba
 * @Project : edupack-backend
 * @Package : com.edupack.exammanagement.services.commands
 * @DATE : 06/25/2025
 */
@Data
public class CreateExamManagementExamAttempt {
    private Long id;

    @NotBlank(message = "Student should be provided")
    private Long student;

    private Integer attemptNumber;

    @NotBlank(message = "Exam should be provided")
    private Long exam;

    @Column(nullable = false)
    private LocalDateTime startTime;

    private LocalDateTime endTime; // Nullable if exam is still ongoing

    private Integer score;

    @Enumerated(EnumType.STRING)
    private ExamAttemptStatus status; // STARTED, SUBMITTED, GRADED
}
