package com.edupack.curriculummanagement.Models;

import com.edupack.commons.jpa.Models.BaseEntity;
import com.edupack.curriculummanagement.services.commands.CreateCurriculumOutcome;
import lombok.Getter;
import lombok.Setter;

import jakarta.persistence.*;

/**
 * @author knowhow
 * @Project IntelliJ IDEA
 * @Package com.edupack.curriculummanagement.Models
 * @Date 23/7/2023
 */
@Entity
@Getter
@Setter
public class CurriculumOutcome extends BaseEntity {
    /* Created by knowhow on 23/7/2023 */

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String title;
    private String description;
    private String level;
    private String assessmentMethod;

    @OneToOne
    private CurriculumCategory category;

    @OneToOne
    private CurriculumGradingCriteria grading;

    public static CurriculumOutcome fromCommand(CreateCurriculumOutcome createCurriculumOutcome) {
        if (createCurriculumOutcome == null) {
            return null;
        }
        CurriculumOutcome curriculumOutcome = new CurriculumOutcome();
        curriculumOutcome.update(createCurriculumOutcome);
        return curriculumOutcome;
    }

    public void update(CreateCurriculumOutcome createCurriculumOutcome) {
        this.setTitle(createCurriculumOutcome.getTitle());
        this.setDescription(createCurriculumOutcome.getDescription());
        this.setLevel(createCurriculumOutcome.getLevel());
        this.setAssessmentMethod(createCurriculumOutcome.getAssessmentMethod());
    }
}
 