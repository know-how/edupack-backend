package com.edupack.Recruitment.context.Models;

import com.edupack.Recruitment.context.services.commands.CreateApplicantCertificates;
import com.edupack.commons.jpa.Models.BaseEntity;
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
public class RecruitmentApplicantCertificates extends BaseEntity {
    /* Created by knowhow on 3/3/2023 */

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String name;

    @Column(nullable = false)
    private String certificate;

    @Column(nullable = false, columnDefinition = "TINYINT(1) DEFAULT 0")
    private Boolean verified;

    @ManyToOne
    private RecruitmentApplicantDetail applicant;

    public static RecruitmentApplicantCertificates fromCommand(CreateApplicantCertificates createApplicantCertificates ){
        if (createApplicantCertificates == null) {
            return null;
        }

        RecruitmentApplicantCertificates recruitmentApplicantCertificates = new RecruitmentApplicantCertificates();
        recruitmentApplicantCertificates.update(createApplicantCertificates);
        return recruitmentApplicantCertificates;
    }

    public void update(CreateApplicantCertificates updateApplicant) {
        this.setName(updateApplicant.getName());
        this.setCertificate(updateApplicant.getCertificate());
    }

}
 