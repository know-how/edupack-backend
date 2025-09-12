package com.edupack.exammanagement.Models;

import com.edupack.commons.jpa.Models.BaseEntity;
import com.edupack.curriculummanagement.Models.CurriculumCourse;
import com.edupack.exammanagement.Models.enums.ExamStatus;
import com.edupack.exammanagement.Models.enums.ExamType;
import com.edupack.exammanagement.services.commands.CreateExamManagementExam;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Set;

/**
 * @author knowhow
 * @Project IntelliJ IDEA
 * @Package com.edupack.exammanagement.Models
 * @Date 23/7/2023
 */
@Entity
@Setter
@Getter
public class ExamManagementExam extends BaseEntity {

    @Column(nullable = false)
    private String title;

    private String description;

    @Column(nullable = false)
    private LocalDateTime startTime;

    @Column(nullable = false)
    private LocalDateTime endTime;

    @Column(nullable = false)
    private Integer durationMinutes; // Duration of the exam in minutes

    @Column(nullable = false)
    private Integer totalMarks;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "course_id", nullable = false)
    private CurriculumCourse course;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private ExamStatus status; // SCHEDULED, ONGOING, COMPLETED, CANCELLED

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private ExamType examType; // Final, INCLASS, MOCK, CANCELLED

    // One-to-many with questions
    @OneToMany(mappedBy = "exam", cascade = CascadeType.ALL, orphanRemoval = true)
    private Set<ExamManagementQuestion> questions = new HashSet<>();

    private String documentUrl;

    // One-to-many with exam attempts
    @OneToMany(mappedBy = "exam", cascade = CascadeType.ALL, orphanRemoval = true)
    private Set<ExamManagementExamAttempt> examAttempts = new HashSet<>();

    public static ExamManagementExam fromCommand(CreateExamManagementExam createExamManagementExam){
        if(createExamManagementExam == null){
            return null;
        }
        ExamManagementExam examManagementExam = new ExamManagementExam();
        examManagementExam.update(createExamManagementExam);
        return examManagementExam;
    }

    public void update(CreateExamManagementExam createExamManagementExam){
        this.setTitle(createExamManagementExam.getTitle());
        this.setDescription(createExamManagementExam.getDescription());
        this.setStartTime(createExamManagementExam.getStartTime());
        this.setEndTime(createExamManagementExam.getEndTime());
        this.setDurationMinutes(createExamManagementExam.getDurationMinutes());
        this.setTotalMarks(createExamManagementExam.getTotalMarks());
        this.setExamType(createExamManagementExam.getExamType());
        this.setStatus(createExamManagementExam.getStatus());
        this.setDocumentUrl(createExamManagementExam.getDocumentUrl());
    }

}
 