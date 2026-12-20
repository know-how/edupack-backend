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
@Table(name = "lms_assignment")
public class LmsAssignment extends BaseEntity {
    @Column(name = "course_id", nullable = false)
    private Long courseId;
    @Column(name = "lecturer_id")
    private Long lecturerId;
    private String title;
    private String description;
    @Column(name = "assignment_type")
    private String assignmentType = "ASSIGNMENT";
    @Column(name = "max_score")
    private BigDecimal maxScore = new BigDecimal("100");
    @Column(name = "due_date")
    private LocalDateTime dueDate;
    private Boolean published = false;
    @Column(name = "attachment_url")
    private String attachmentUrl;
    @Column(name = "academic_year_id")
    private Long academicYearId;
    @Column(name = "semester_id")
    private Long semesterId;
}
