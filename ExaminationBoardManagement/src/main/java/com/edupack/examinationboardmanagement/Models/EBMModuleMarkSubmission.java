package com.edupack.examinationboardmanagement.Models;

import com.edupack.admission.Models.AdmissionStudent;
import com.edupack.commons.jpa.Models.BaseEntity;
import com.edupack.curriculummanagement.Models.CurriculumCourse;
import com.edupack.examinationboardmanagement.Models.enums.MarkType;
import com.edupack.examinationboardmanagement.Models.enums.SubmissionStatus;
import com.edupack.examinationboardmanagement.services.commands.CreateEBMModuleMarkSubmission;
import com.edupack.usermanager.user.model.User;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

/**
 * @Author : Knowleldge Kwaramba
 * @Project : edupack-backend
 * @Package : com.edupack.examinationboardmanagement.Models
 * @DATE : 06/22/2025
 */

@Entity
@Getter
@Setter
public class EBMModuleMarkSubmission extends BaseEntity {



    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "module_id", nullable = false)
    private CurriculumCourse curriculumCourse;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "student_id", nullable = false)
    private AdmissionStudent student;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "examiner_id", nullable = false)
    private User examiner; // The teacher who submitted these marks

    @Column(nullable = false)
    private Double rawMark; // The initial mark before moderation/scaling

    private Double moderatedMark; // Mark after internal moderation

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private MarkType markType; // COURSEWORK, EXAM, FINAL_COMBINED

    @Column(nullable = false)
    private LocalDateTime submissionDate;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private SubmissionStatus status; // PENDING_MODERATION, MODERATED, AWAITING_BOARD, APPROVED

    // Unique constraint for mark type and student for a module
//    @UniqueConstraint(columnNames = {"module_id", "student_id", "mark_type"})
//    private static class UniqueMarkPerStudentModule {}

    public static EBMModuleMarkSubmission fromCommand(CreateEBMModuleMarkSubmission CreateEBMModuleMarkSubmission) {
        if(CreateEBMModuleMarkSubmission == null){
            return null;
        }
        val moduleMarkSubmission = new EBMModuleMarkSubmission();
        moduleMarkSubmission.update(CreateEBMModuleMarkSubmission);
        return moduleMarkSubmission;
    }

    public void update(CreateEBMModuleMarkSubmission CreateEBMModuleMarkSubmission) {
        this.setRawMark(CreateEBMModuleMarkSubmission.getRawMark());
        this.setModeratedMark(CreateEBMModuleMarkSubmission.getModeratedMark());
        this.setMarkType(CreateEBMModuleMarkSubmission.getMarkType());
        this.setSubmissionDate(CreateEBMModuleMarkSubmission.getSubmissionDate());
        this.setStatus(CreateEBMModuleMarkSubmission.getStatus());
    }
}

