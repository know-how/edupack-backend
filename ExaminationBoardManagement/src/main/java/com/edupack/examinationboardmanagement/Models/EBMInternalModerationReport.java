package com.edupack.examinationboardmanagement.Models;

import com.edupack.commons.jpa.Models.BaseEntity;
import com.edupack.curriculummanagement.Models.CurriculumCourse;
import com.edupack.examinationboardmanagement.Models.enums.MeetingStatus;
import com.edupack.examinationboardmanagement.Models.enums.ReportStatus;
import com.edupack.examinationboardmanagement.services.commands.CreateEBMInternalModerationReport;
import com.edupack.usermanager.user.model.User;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.val;

import java.time.LocalDateTime;

/**
 * @Author : Knowleldge Kwaramba
 * @Project : edupack-backend
 * @Package : com.edupack.examinationboardmanagement.Models
 * @DATE : 06/22/2025
 */
@Entity
@Setter
@Getter
public class EBMInternalModerationReport extends BaseEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    private CurriculumCourse curriculumCourse;

    @ManyToOne(fetch = FetchType.LAZY)
    private User moderator;

    @Column(columnDefinition = "TEXT")
    private String comments;

    private Boolean adjustmentsRecommended;

    @Column(columnDefinition = "TEXT")
    private String adjustmentDetails;

    private LocalDateTime reportDate;

    @Enumerated(EnumType.STRING)
    private ReportStatus status;

    public static EBMInternalModerationReport fromCommand(CreateEBMInternalModerationReport createEBMInternalModerationReport) {
        if (createEBMInternalModerationReport == null) {
            return null;
        }
        val ebmInternalModerationReport = new EBMInternalModerationReport();
        ebmInternalModerationReport.update(createEBMInternalModerationReport);
        return ebmInternalModerationReport;
    }

    public void update(CreateEBMInternalModerationReport createEBMInternalModerationReport) {
        this.setComments(createEBMInternalModerationReport.getComments());
        this.setAdjustmentsRecommended(createEBMInternalModerationReport.getAdjustmentsRecommended());
        this.setAdjustmentDetails(createEBMInternalModerationReport.getAdjustmentDetails());
        this.setReportDate(createEBMInternalModerationReport.getReportDate());
        this.setStatus(createEBMInternalModerationReport.getStatus());
    }
}
