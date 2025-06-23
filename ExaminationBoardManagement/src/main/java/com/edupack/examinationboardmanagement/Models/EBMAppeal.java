package com.edupack.examinationboardmanagement.Models;

import com.edupack.admission.Models.AdmissionStudent;
import com.edupack.commons.jpa.Models.BaseEntity;
import com.edupack.examinationboardmanagement.Models.enums.AppealStatus;
import com.edupack.examinationboardmanagement.services.commands.CreateEBMAppeal;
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
@Getter
@Setter
public class EBMAppeal extends BaseEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name= "student_id", nullable = false)
    private AdmissionStudent student;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name= "original_board_decission_id", nullable = false)
    private EBMBoardDecision originaBoardDecision;

    @Column(columnDefinition = "TEXT", nullable = false)
    private String groundsForAppeal;

    @Column(columnDefinition = "TEXT")
    private String supportingDocuments;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private AppealStatus status;

    @Column(columnDefinition = "TEXT")
    private String committeeRecommendation;

    @Column(columnDefinition = "TEXT")
    private String finalDecision;

    private LocalDateTime decisionDate;

    public static EBMAppeal fromCommand(CreateEBMAppeal createEBMAppeal){
        if(createEBMAppeal == null){
            return null;
        }
        EBMAppeal ebmAppeal = new EBMAppeal();
        ebmAppeal.update(createEBMAppeal);
        return ebmAppeal;
    }

    public void update(CreateEBMAppeal createEBMAppeal){
        this.setDecisionDate(createEBMAppeal.getDecisionDate());
        this.setFinalDecision(createEBMAppeal.getFinalDecision());
        this.setCommitteeRecommendation(createEBMAppeal.getCommitteeRecommendation());
        this.setStatus(createEBMAppeal.getStatus());
        this.setSupportingDocuments(createEBMAppeal.getSupportingDocuments());
        this.setGroundsForAppeal(createEBMAppeal.getGroundsForAppeal());
    }
}
