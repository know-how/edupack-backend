package com.edupack.EmployeeEngagement.context.Models;

import com.edupack.commons.jpa.Models.BaseEntity;
import com.fasterxml.jackson.annotation.JsonManagedReference;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

/**
 * @Author : Knowleldge Kwaramba
 * @Project : edupack-backend
 * @Package : com.edupack.EmployeeEngagement.context.Models
 * @DATE : 09/20/2025-21:03
 */
@Entity
@Setter
@Getter
public class HumanResourceEngagementSurveyResponse extends BaseEntity {
    private String respondentId; // Anonymous or linked to an Employee ID
    private Double completionPercentage;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "survey_id")
    private HumanResourceEngagementSurvey survey;

    @OneToMany(mappedBy = "surveyResponse", cascade = CascadeType.ALL)
    @JsonManagedReference
    private List<HumanResourceEngagementSurveyResponseAnswer> answers;
}

