package com.edupack.Recruitment.context.Models;

import com.edupack.Hr.context.Models.HumanResourceEmployee;
import com.edupack.enums.Priority;
import com.edupack.Recruitment.context.services.commands.CreateInterview;
import com.edupack.commons.jpa.Models.BaseEntity;
import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.Getter;
import lombok.Setter;
import lombok.val;

import jakarta.persistence.*;

/**
 * @author knowhow
 * @Project IntelliJ IDEA
 * @Package com.edupack.Recruitment.context.models
 * @Date 5/3/2023
 */

@Entity
@Getter
@Setter
public class RecruitmentApplicantInterview extends BaseEntity {
    /* Created by knowhow on 5/3/2023 */

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private Integer personalityScore;

    @ManyToOne
    private HumanResourceEmployee employee;

    @Column(nullable = false)
    private Integer appearanceScore;

    @Column(nullable = false)
    private Integer confidenceScore;

    @Column(nullable = false)
    private Integer knowledgeScore;

    @Column(nullable = false)
    private String notes;

    @Enumerated(EnumType.STRING)
    private Priority priority;

    @ManyToOne()
    @JsonIgnore
    private RecruitmentApplicantDetail applicant;

    @ManyToOne()
    @JsonIgnore
    private RecruitmentJobVacant vacant;

    public static RecruitmentApplicantInterview fromCommand(CreateInterview createInterview){
        if (createInterview == null) {
            return null;
        }
        val interview = new RecruitmentApplicantInterview();
        interview.update(createInterview);
        return interview;
    }

    public  void update(CreateInterview createInterview){
        this.setAppearanceScore(createInterview.getAppearanceScore());
        this.setPersonalityScore(createInterview.getPersonalityScore());
        this.setConfidenceScore(createInterview.getConfidenceScore());
        this.setKnowledgeScore(createInterview.getKnowledgeScore());
        this.setNotes(createInterview.getNotes());
        this.setPriority(createInterview.getPriority());
    }
}
 