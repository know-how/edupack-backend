package com.edupack.Recruitment.context.Models;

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
    private Integer personality_score;

    @Column(nullable = false)
    private Integer appearance_score;

    @Column(nullable = false)
    private Integer confidence_score;

    @Column(nullable = false)
    private String notes;

    @Enumerated(EnumType.STRING)
    private Priority priority;

    @ManyToOne()
    @JsonIgnore
    private RecruitmentApplicantDetail applicant;

    public static RecruitmentApplicantInterview fromCommand(CreateInterview createInterview){
        if (createInterview == null) {
            return null;
        }
        val interview = new RecruitmentApplicantInterview();
        interview.update(createInterview);
        return interview;
    }

    public  void update(CreateInterview createInterview){
        this.setAppearance_score(createInterview.getAppearance_score());
        this.setPersonality_score(createInterview.getPersonality_score());
        this.setConfidence_score(createInterview.getConfidence_score());
        this.setNotes(createInterview.getNotes());
        this.setPriority(createInterview.getPriority());
    }
}
 