package com.edupack.EmployeeEngagement.context.Models;

import com.edupack.EmployeeEngagement.context.Models.enums.SurveyType;
import com.edupack.EmployeeEngagement.context.services.commands.CreateHumanResourceEngagementSurvey;
import com.edupack.commons.jpa.Models.BaseEntity;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.List;

/**
 * @Author : Knowleldge Kwaramba
 * @Project : edupack-backend
 * @Package : com.edupack.EmployeeEngagement.context.Models
 * @DATE : 09/20/2025-17:15
 */
@Entity
@Setter
@Getter
public class HumanResourceEngagementSurvey extends BaseEntity {
    private String title;

    @Column(columnDefinition = "TEXT")
    private String description;

    @Enumerated(EnumType.STRING)
    private SurveyType type;

    private LocalDateTime startDate;

    private LocalDateTime endDate;

    private boolean status = true;

    // We simplify the relationship. A Survey is composed of Questions, which belong to Sections.
    // The many-to-many is handled implicitly by querying questions via their sections.
    // If you need to add ad-hoc questions to a survey, a @ManyToMany would be appropriate here.
    @ManyToMany
    @JoinTable(
            name = "survey_section",
            joinColumns = @JoinColumn(name = "survey_id"),
            inverseJoinColumns = @JoinColumn(name = "section_id")
    )
    private List<HumanResourceEngagementSection> sections;

    // Link to the AI analysis results
    @OneToOne(mappedBy = "survey", cascade = CascadeType.ALL)
    private HumanResourceEngagementAnalysisResult analysisResult;

    public static HumanResourceEngagementSurvey fromCommand(CreateHumanResourceEngagementSurvey createHumanResourceEngagementSurvey) {
        if (createHumanResourceEngagementSurvey == null) {
            return null;
        }

        HumanResourceEngagementSurvey humanResourceEngagementSurvey = new HumanResourceEngagementSurvey();
        humanResourceEngagementSurvey.update(createHumanResourceEngagementSurvey);
        return humanResourceEngagementSurvey;
    }

    public void update(CreateHumanResourceEngagementSurvey createHumanResourceEngagementSurvey) {
        this.setTitle(createHumanResourceEngagementSurvey.getTitle());
        this.setStartDate(createHumanResourceEngagementSurvey.getStartDate());
        this.setEndDate(createHumanResourceEngagementSurvey.getEndDate());
        this.setDescription(createHumanResourceEngagementSurvey.getDescription());
        this.setType(createHumanResourceEngagementSurvey.getType());
    }
}
