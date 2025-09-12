package com.edupack.exammanagement.Models;

import com.edupack.admission.Models.AdmissionStudent;
import com.edupack.commons.jpa.Models.BaseEntity;
import com.edupack.exammanagement.Models.enums.ExamAttemptStatus;
import com.edupack.exammanagement.services.commands.CreateExamManagementExamAttempt;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Set;

/**
 * @Author : Knowleldge Kwaramba
 * @Project : edupack-backend
 * @Package : com.edupack.exammanagement.Models
 * @DATE : 06/22/2025
 */
@Entity
@Setter
@Getter
public class ExamManagementExamAttempt extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "student_id", nullable = false)
    private AdmissionStudent student;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "exam_id", nullable = false)
    private ExamManagementExam exam;

    @Column(nullable = false)
    private LocalDateTime startTime;

    private LocalDateTime endTime; // Nullable if exam is still ongoing

    private Integer score;

    private Integer attemptNumber;

    @Enumerated(EnumType.STRING)
    private ExamAttemptStatus status; // STARTED, SUBMITTED, GRADED

    // One-to-many with student answers
    @OneToMany(mappedBy = "examAttempt", cascade = CascadeType.ALL, orphanRemoval = true)
    private Set<ExamManagementStudentAnswer> studentAnswers = new HashSet<>();

    public static ExamManagementExamAttempt fromCommand(CreateExamManagementExamAttempt createExamManagementExamAttempt){
        if(createExamManagementExamAttempt == null){
            return null;
        }
        ExamManagementExamAttempt examManagementExamAttempt = new ExamManagementExamAttempt();
        examManagementExamAttempt.update(createExamManagementExamAttempt);
        return examManagementExamAttempt;
    }

    public void update(CreateExamManagementExamAttempt createExamManagementExamAttempt){
        this.setStartTime(createExamManagementExamAttempt.getStartTime());
        this.setEndTime(createExamManagementExamAttempt.getEndTime());
        this.setAttemptNumber(createExamManagementExamAttempt.getAttemptNumber());
        this.setScore(createExamManagementExamAttempt.getScore());
        this.setStatus(createExamManagementExamAttempt.getStatus());
    }

}
