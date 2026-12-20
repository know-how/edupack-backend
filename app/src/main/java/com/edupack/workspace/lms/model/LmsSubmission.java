package com.edupack.workspace.lms.model;

import com.edupack.commons.jpa.Models.BaseEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Getter
@Setter
@Entity
@Table(name = "lms_submission")
public class LmsSubmission extends BaseEntity {
    @Column(name = "assignment_id", nullable = false)
    private Long assignmentId;
    @Column(name = "student_id", nullable = false)
    private Long studentId;
    @Column(name = "course_id")
    private Long courseId;
    @Column(name = "student_name")
    private String studentName;
    private String content;
    @Column(name = "file_url")
    private String fileUrl;
    @Column(name = "submitted_at")
    private LocalDateTime submittedAt;
    private String status = "SUBMITTED";
    @Column(precision = 19, scale = 4)
    private BigDecimal score;
    private String feedback;
    @Column(name = "graded_at")
    private LocalDateTime gradedAt;
    @Column(name = "graded_by")
    private String gradedBy;
}
