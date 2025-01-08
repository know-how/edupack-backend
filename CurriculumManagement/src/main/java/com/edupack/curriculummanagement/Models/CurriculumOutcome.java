package com.edupack.curriculummanagement.Models;

import com.edupack.commons.jpa.BaseEntity;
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

    String title;
    String description;
    String level;
    String assessment_method;

    @OneToOne
    CurriculumCategory category;

    @OneToOne
    CurriculumGradingCriteria grading;
}
 