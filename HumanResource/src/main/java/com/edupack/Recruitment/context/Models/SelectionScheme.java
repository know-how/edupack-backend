package com.edupack.Recruitment.context.Models;

import com.edupack.commons.jpa.Models.BaseEntity;
import lombok.Getter;
import lombok.Setter;

import jakarta.persistence.*;

/**
 * Recruitment selection scheme: scoring weights used to evaluate applicants.
 */
@Entity
@Getter
@Setter
public class SelectionScheme extends BaseEntity {

    @Column(nullable = false)
    private String name;

    @Column(length = 500)
    private String description;

    @Column(name = "academic_weight")
    private Integer academicWeight = 30;

    @Column(name = "experience_weight")
    private Integer experienceWeight = 20;

    @Column(name = "interview_weight")
    private Integer interviewWeight = 50;

    @Column(name = "minimum_score")
    private Integer minimumScore = 50;

    @Column(length = 20)
    private String status = "ACTIVE";
}
