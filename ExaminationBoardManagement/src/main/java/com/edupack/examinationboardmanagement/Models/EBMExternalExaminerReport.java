package com.edupack.examinationboardmanagement.Models;

import com.edupack.commons.jpa.Models.BaseEntity;
import com.edupack.curriculummanagement.Models.CurriculumCourse;
import com.edupack.examinationboardmanagement.Models.enums.ExternalExaminerReportStatus;
import com.edupack.examinationboardmanagement.services.commands.CreateEBMExternalExaminerReport;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.val;
import org.springframework.stereotype.Service;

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
public class EBMExternalExaminerReport extends BaseEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    private EBMExternalExaminer ebmExternalExaminer;

    @ManyToOne(fetch = FetchType.LAZY)
    private CurriculumCourse  curriculumCourse;

    @Column(columnDefinition = "TEXT")
    private String reportContent;

    private LocalDateTime submissionDate;

    @Enumerated(EnumType.STRING)
    private ExternalExaminerReportStatus status;

    private LocalDateTime acknowledgementDate;

    public static EBMExternalExaminerReport fromCommand(CreateEBMExternalExaminerReport createEBMExternalExaminerReport) {
        if (createEBMExternalExaminerReport == null) {
            return null;
        }
        val ebmExternalExaminerReport = new EBMExternalExaminerReport();
        ebmExternalExaminerReport.update(createEBMExternalExaminerReport);
        return ebmExternalExaminerReport;
    }

    public void update(CreateEBMExternalExaminerReport createEBMExternalExaminerReport){
        this.setReportContent(createEBMExternalExaminerReport.getReportContent());
        this.setSubmissionDate(createEBMExternalExaminerReport.getSubmissionDate());
        this.setStatus(createEBMExternalExaminerReport.getStatus());
        this.setAcknowledgementDate(createEBMExternalExaminerReport.getAcknowledgementDate());
    }
}
