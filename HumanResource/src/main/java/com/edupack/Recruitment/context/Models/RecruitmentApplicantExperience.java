package com.edupack.Recruitment.context.Models;

import com.edupack.Recruitment.context.services.commands.CreateExperience;
import com.edupack.commons.jpa.BaseEntity;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Getter;
import lombok.Setter;
import lombok.val;
import org.hibernate.annotations.CreationTimestamp;

import jakarta.persistence.*;

import java.util.Date;


/**
 * @author knowhow
 * @Project IntelliJ IDEA
 * @Package com.edupack.Recruitment.context.models
 * @Date 3/3/2023
 */
@Entity
@Getter
@Setter
public class RecruitmentApplicantExperience extends BaseEntity {
    /* Created by knowhow on 3/3/2023 */

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String company;

    @Column(nullable = false)
    private String title;

    @Column(nullable = false)
    private String duties;

    @CreationTimestamp
    @Column
    @Temporal(TemporalType.TIMESTAMP)
    @JsonFormat(timezone = "Africa/Harare", locale = "en_ZW", shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd HH:mm:ss")
    private Date startDate;

    @CreationTimestamp
    @Column
    @Temporal(TemporalType.TIMESTAMP)
    @JsonFormat(timezone = "Africa/Harare", locale = "en_ZW", shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd HH:mm:ss")
    private Date endDate;

    @Column
    private Boolean current;

    @ManyToOne(fetch = FetchType.LAZY)
    private RecruitmentApplicantDetail applicant;

    public static RecruitmentApplicantExperience fromCommands(CreateExperience createExperience){
        if (createExperience == null) {
            return null;
        }
        val experience = new RecruitmentApplicantExperience();
        experience.update(createExperience);
        return experience;
    }

    public void update(CreateExperience updateExperience){
        this.setCompany(updateExperience.getCompany());
        this.setTitle(updateExperience.getTitle());
        this.setDuties(updateExperience.getDuties());
        this.setStartDate(updateExperience.getStartDate());
        this.setEndDate(updateExperience.getEndDate());
        this.setCurrent(updateExperience.getCurrent());
    }
}
 