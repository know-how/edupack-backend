package com.edupack.Recruitment.context.Models;

import com.edupack.Recruitment.context.services.commands.CreateSkills;
import com.edupack.commons.jpa.BaseEntity;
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
public class RecruitmentApplicantSkills extends BaseEntity {
    /* Created by knowhow on 3/3/2023 */

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String skill;

    @ManyToOne(fetch = FetchType.LAZY)
    private RecruitmentApplicantDetail applicant;

    public static RecruitmentApplicantSkills fromCommand(CreateSkills createSkills){
        if (createSkills == null) {
            return null;
        }

        RecruitmentApplicantSkills recruitmentApplicantSkills = new RecruitmentApplicantSkills();
        recruitmentApplicantSkills.update(createSkills);
        return recruitmentApplicantSkills;
    }

    public void update(CreateSkills updateSkill){
        this.setSkill(updateSkill.getSkill());
    }
}
 