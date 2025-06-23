package com.edupack.examinationboardmanagement.Models;

import com.edupack.admission.Models.AdmissionStudent;
import com.edupack.commons.jpa.Models.BaseEntity;
import com.edupack.curriculummanagement.Models.CurriculumCourse;
import com.edupack.examinationboardmanagement.Models.enums.MisconductPenalty;
import com.edupack.examinationboardmanagement.Models.enums.MisconductStatus;
import com.edupack.examinationboardmanagement.services.commands.CreateEBMAcademicMisconductCase;
import com.edupack.usermanager.user.model.User;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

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
public class EBMAcademicMisconductCase extends BaseEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
//    @JoinColumn(name = "student_id", nullable = false)
    private AdmissionStudent student;

    @ManyToOne(fetch = FetchType.LAZY)
    private CurriculumCourse curriculumCourse;

    @Column(columnDefinition = "TEXT",nullable = false)
    private String allegedInfraction; //description of misconduct

    @Column(columnDefinition = "TEXT",nullable = false)
    private String evidence; //path to evidence documents of misconduct

    private LocalDateTime reportingDate;

    @ManyToOne(fetch = FetchType.LAZY)
    private User reportedBy;

    @Enumerated(EnumType.STRING)
    private MisconductStatus  misconductStatus;

    @Column(columnDefinition = "TEXT")
    private String committeeRecommendation;

    @Column(columnDefinition = "TEXT")
    private String boardDecision;

    @Enumerated(EnumType.STRING)
    private MisconductPenalty penaltyApplied;

    private LocalDateTime decisionDate;

    public static EBMAcademicMisconductCase fromCommand(CreateEBMAcademicMisconductCase createEBMAcademicMisconductCase) {
        if (createEBMAcademicMisconductCase == null) {
            return null;
        }
        EBMAcademicMisconductCase ebmAcademicMisconductCase = new EBMAcademicMisconductCase();
        ebmAcademicMisconductCase.update(createEBMAcademicMisconductCase);
        return ebmAcademicMisconductCase;
    }

    public void update(CreateEBMAcademicMisconductCase createEBMAcademicMisconductCase) {
        this.setAllegedInfraction(createEBMAcademicMisconductCase.getAllegedInfraction());
        this.setEvidence(createEBMAcademicMisconductCase.getEvidence());
        this.setReportingDate(createEBMAcademicMisconductCase.getReportingDate());
        this.setMisconductStatus(createEBMAcademicMisconductCase.getMisconductStatus());
        this.setCommitteeRecommendation(createEBMAcademicMisconductCase.getCommitteeRecommendation());
        this.setBoardDecision(createEBMAcademicMisconductCase.getBoardDecision());
        this.setPenaltyApplied(createEBMAcademicMisconductCase.getPenaltyApplied());
        this.setDecisionDate(createEBMAcademicMisconductCase.getDecisionDate());
    }

}
