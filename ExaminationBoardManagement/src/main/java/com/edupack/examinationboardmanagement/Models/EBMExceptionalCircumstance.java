package com.edupack.examinationboardmanagement.Models;

import com.edupack.admission.Models.AdmissionStudent;
import com.edupack.commons.jpa.Models.BaseEntity;
import com.edupack.examinationboardmanagement.Models.enums.ExceptionalCircumstanceStatus;
import com.edupack.examinationboardmanagement.services.commands.CreateEBMAcademicMisconductCase;
import com.edupack.examinationboardmanagement.services.commands.CreateEBMExceptionalCircumstance;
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
public class EBMExceptionalCircumstance extends BaseEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    private AdmissionStudent student;

    @Column(columnDefinition = "TEXT")
    private String reason; //student stated reason

    @Column(columnDefinition = "TEXT")
    private String supportingDocumentation;

    private LocalDateTime submissionDate;

    @Enumerated(EnumType.STRING)
    private ExceptionalCircumstanceStatus exceptionalCircumstanceStatus;

    @Column(columnDefinition = "TEXT")
    private String committeeRecommendation;

    private LocalDateTime decisionDate;

    public static EBMExceptionalCircumstance fromCommand(CreateEBMExceptionalCircumstance createEBMExceptionalCircumstance) {
        if (createEBMExceptionalCircumstance == null) {
            return null;
        }

        EBMExceptionalCircumstance exceptionalCircumstance = new EBMExceptionalCircumstance();
        exceptionalCircumstance.update(createEBMExceptionalCircumstance);
        return exceptionalCircumstance;
    }

    public void update(CreateEBMExceptionalCircumstance createEBMExceptionalCircumstance) {
        this.setReason(createEBMExceptionalCircumstance.getReason());
        this.setSupportingDocumentation(createEBMExceptionalCircumstance.getSupportingDocumentation());
        this.setSubmissionDate(createEBMExceptionalCircumstance.getSubmissionDate());
        this.setExceptionalCircumstanceStatus(createEBMExceptionalCircumstance.getExceptionalCircumstanceStatus());
        this.setCommitteeRecommendation(createEBMExceptionalCircumstance.getCommitteeRecommendation());
        this.setDecisionDate(createEBMExceptionalCircumstance.getDecisionDate());
    }
}
