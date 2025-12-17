package com.edupack.EmployeeEngagement.context.Models;

import com.edupack.commons.jpa.Models.BaseEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToOne;
import lombok.Getter;
import lombok.Setter;

/**
 * @Author : Knowleldge Kwaramba
 * @Project : edupack-backend
 * @Package : com.edupack.EmployeeEngagement.context.Models
 * @DATE : 09/20/2025-17:27
 */
@Entity
@Setter
@Getter
public class HumanResourceEngagementAnalysisResult extends BaseEntity {
    private String overallSentiment; // e.g., POSITIVE, NEGATIVE, NEUTRAL
    private double sentimentScore;   // e.g., 0.85

    @Column(columnDefinition = "TEXT")
    private String summary;          // Key themes identified by AI

    @Column(columnDefinition = "TEXT")
    private String recommendations;  // Actionable recommendations from AI

    @OneToOne
    @JoinColumn(name = "survey_id", referencedColumnName = "id")
    private HumanResourceEngagementSurvey survey;
}
