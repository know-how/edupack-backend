package com.edupack.exammanagement.services.commands;

import com.edupack.exammanagement.Models.ExamManagementQuestion;
import com.edupack.exammanagement.Models.enums.ExamStatus;
import com.edupack.exammanagement.Models.enums.ExamType;
import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Set;

/**
 * @Author : Knowleldge Kwaramba
 * @Project : edupack-backend
 * @Package : com.edupack.exammanagement.services.commands
 * @DATE : 06/25/2025
 */
@Data
public class CreateExamManagementExam {
    @JsonIgnore
    private Long id;

    @NotBlank(message = "Title should be provided")
    private String title;

    @NotBlank(message = "Description should be provided")
    private String description;

    @NotBlank(message = "Start date and time should be provided")
    private LocalDateTime startTime;

    @NotBlank(message = "End date should be provided")
    private LocalDateTime endTime;

    @NotBlank(message = "Exam duration in minutes should be provided")
    private Integer durationMinutes; // Duration of the exam in minutes

    @NotBlank(message = "Total marks should be provided")
    private Integer totalMarks;

    @NotBlank(message = "course should be provided")
    private Long course;

    @Enumerated(EnumType.STRING)
    @NotBlank(message = "Exam status should be provided")
    private ExamStatus status; // SCHEDULED, ONGOING, COMPLETED, CANCELLED

    @Enumerated(EnumType.STRING)
    @NotBlank(message = "Exam type should be provided")
    private ExamType examType; // Final, INCLASS, MOCK, CANCELLED

    // One-to-many with questions
    @OneToMany(mappedBy = "exam", cascade = CascadeType.ALL, orphanRemoval = true)
    private Set<ExamManagementQuestion> questions = new HashSet<>();

    private String documentUrl;
}
