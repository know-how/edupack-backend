package com.edupack.Recruitment.context.Models;

import com.edupack.Recruitment.context.services.commands.CreateEducation;
import com.edupack.commons.jpa.Models.BaseEntity;
import com.edupack.enums.EducationLevel;
import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.Getter;
import lombok.Setter;

import jakarta.persistence.*;

/**
 * @author knowhow
 * @Project IntelliJ IDEA
 * @Package com.edupack.Recruitment.context.models
 * @Date 3/3/2023
 */
@Entity
@Getter
@Setter
public class RecruitmentApplicantEducation extends BaseEntity {
    /* Created by knowhow on 3/3/2023 */

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String school;

    @Column(nullable = false)
    @Enumerated(EnumType.STRING)
    private EducationLevel level;

    @ManyToOne()
    @JsonIgnore
    private RecruitmentApplicantDetail applicant;

    public static RecruitmentApplicantEducation fromCommand(CreateEducation createEducation){
        if (createEducation == null) {
            return null;
        }
        RecruitmentApplicantEducation recruitmentApplicantEducation = new RecruitmentApplicantEducation();
        recruitmentApplicantEducation.update(createEducation);
        return recruitmentApplicantEducation;
    }

    public void update(CreateEducation createEducation){
        this.setSchool(createEducation.getSchool());
        this.setLevel(createEducation.getLevel());
    }
}
 