package com.edupack.examinationboardmanagement.Models;

import com.edupack.admission.Models.AdmissionStudent;
import com.edupack.commons.jpa.Models.BaseEntity;
import com.edupack.curriculummanagement.Models.CurriculumCourse;
import com.edupack.examinationboardmanagement.Models.enums.DecisionType;
import com.edupack.examinationboardmanagement.services.commands.CreateEBMBoardDecision;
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
public class EBMBoardDecision extends BaseEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    private EBMExaminationBoardMeeting meeting;

    @Enumerated(EnumType.STRING)
    private DecisionType decisionType;

    @ManyToOne(fetch = FetchType.LAZY)
    private CurriculumCourse course;

    @ManyToOne(fetch = FetchType.LAZY)
    private AdmissionStudent student;

    @Column(columnDefinition = "TEXT")
    private String decisionDetails;

    private Double olddMark; // For scaling decision
    private Double newdMark; // For scaling decision

    private LocalDateTime decisionDate;

    @ManyToOne(fetch = FetchType.LAZY)
    private User  recordedBy;

    public static EBMBoardDecision fromCommand(CreateEBMBoardDecision createEBMBoardDecision) {
        if (createEBMBoardDecision == null) {
            return null;
        }
        EBMBoardDecision ebmBoardDecision = new EBMBoardDecision();
        ebmBoardDecision.update(createEBMBoardDecision);
        return ebmBoardDecision;
    }

    public void update(CreateEBMBoardDecision createEBMBoardDecision) {
        this.setDecisionType(createEBMBoardDecision.getDecisionType());
        this.setDecisionDetails(createEBMBoardDecision.getDecisionDetails());
        this.setOlddMark(createEBMBoardDecision.getOlddMark());
        this.setNewdMark(createEBMBoardDecision.getNewdMark());
        this.setDecisionDate(createEBMBoardDecision.getDecisionDate());
    }
}
