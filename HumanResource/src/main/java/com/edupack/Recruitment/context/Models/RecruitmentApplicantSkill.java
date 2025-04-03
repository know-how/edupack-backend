package com.edupack.Recruitment.context.Models;

import com.edupack.Recruitment.context.services.commands.CreateSkills;
import com.edupack.commons.jpa.Models.BaseEntity;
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
public class RecruitmentApplicantSkill extends BaseEntity {
    /* Created by knowhow on 3/3/2023 */

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String skill;

    @Column(nullable = false)
    private Integer years;

    @ManyToOne()
    @JsonIgnore
    private RecruitmentApplicantDetail applicant;

    public static RecruitmentApplicantSkill fromCommand(CreateSkills createSkills){
        if (createSkills == null) {
            return null;
        }

        RecruitmentApplicantSkill recruitmentApplicantSkill = new RecruitmentApplicantSkill();
        recruitmentApplicantSkill.update(createSkills);
        return recruitmentApplicantSkill;
    }

    public void update(CreateSkills updateSkill){
        this.setSkill(updateSkill.getSkill());
        this.setYears(updateSkill.getYears());
    }
}
 