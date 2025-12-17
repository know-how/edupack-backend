package com.edupack.Recruitment.context.Models;

import com.edupack.Recruitment.context.services.commands.CreateApplicant;
import com.edupack.commons.enums.Gender;
import com.edupack.commons.jpa.Models.BaseEntity;
import com.edupack.enums.MaritalStatus;
import com.edupack.enums.EmploymentStatus;
import com.edupack.enums.Title;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Getter;
import lombok.Setter;

import jakarta.persistence.*;

import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;

/**
 * @author knowhow
 * @Project IntelliJ IDEA
 * @Package com.edupack.Recruitment.context.models
 * @Date 15/11/2022
 */
@Entity
@Getter
@Setter
public class RecruitmentApplicantDetail extends BaseEntity {
    /* Created by knowhow on 15/11/2022 */

    @Column(nullable = false)
    private String firstname;

    private String middlename;

    @Column(nullable = false)
    @Enumerated(EnumType.STRING)
    private Title title;

    @Column(nullable = false)
    private String lastname;

    @Enumerated(EnumType.STRING)
    private Gender gender;

    @Enumerated(EnumType.STRING)
    private MaritalStatus maritalStatus;

    @Column(nullable = false)
    // @Temporal(TemporalType.DATE)
    @JsonFormat(pattern = "dd/MM/yyyy", shape = JsonFormat.Shape.STRING, timezone = "Africa/Harare", locale = "en_ZW")
    private LocalDate dateOfBirth;

    @Column(nullable = false)
    private String nationality;

    private String nationalId;

    @Column(unique = true)
    private String email;

    private String address;

    @Column(unique = true, nullable = false)
    private String phoneNumber;

    @OneToMany(mappedBy = "applicant")
    private List<RecruitmentApplicantEducation> educations;

    @OneToMany(mappedBy = "applicant")
    private List<RecruitmentApplicantExperience> experiences;

    @OneToMany(mappedBy = "applicant")
    private List<RecruitmentApplicantSkill> skills;

    @OneToMany(mappedBy = "applicant")
    private List<RecruitmentApplicantInterview> interviews;

    @JsonIgnoreProperties(value = { "applicants", "hibernateLazyInitializer" })
    @ManyToMany(fetch = FetchType.EAGER)
    @JoinTable(name = "recruitment_applicant_detail_vacancies", // This MUST match the actual table name
            joinColumns = { @JoinColumn(name = "recruitment_applicant_detail_id", referencedColumnName = "ID") }, // Correct
                                                                                                                  // join
                                                                                                                  // column
            inverseJoinColumns = { @JoinColumn(name = "vacancies_id", referencedColumnName = "ID") }) // Correct inverse
                                                                                                      // join column
    private List<RecruitmentJobVacant> vacancies;

    // @ManyToOne(fetch = FetchType.LAZY, cascade = CascadeType.ALL)
    // @JsonIgnoreProperties(value = {"applications", "hibernateLazyInitializer"})
    // private RecruitmentApplicantApprovalStage stage;

    private String resume;

    @Enumerated(EnumType.STRING)
    private EmploymentStatus employmentStatus;

    // AI Integration Fields
    private Double aiScore;

    private String interviewStatus; // e.g., PENDING, SCHEDULED, COMPLETED

    public static RecruitmentApplicantDetail fromCommand(CreateApplicant createApplicant) {
        if (createApplicant == null) {
            return null;
        }

        RecruitmentApplicantDetail recruitmentApplicantDetail = new RecruitmentApplicantDetail();
        recruitmentApplicantDetail.update(createApplicant);
        return recruitmentApplicantDetail;
    }

    public void update(CreateApplicant updateApplicant) {
        this.setFirstname(updateApplicant.getFirstname());
        this.setTitle(updateApplicant.getTitle());
        this.setMiddlename(updateApplicant.getMiddlename());
        this.setLastname(updateApplicant.getLastname());
        this.setEmail(updateApplicant.getEmail());
        this.setAddress(updateApplicant.getAddress());
        this.setDateOfBirth(updateApplicant.getDateOfBirth());
        this.setGender(updateApplicant.getGender());
        this.setPhoneNumber(updateApplicant.getPhoneNumber());
        this.setNationality(updateApplicant.getNationality());
        this.setNationalId(updateApplicant.getNationalId());
        this.setEmploymentStatus(updateApplicant.getEmploymentStatus());
        this.setMaritalStatus(updateApplicant.getMaritalStatus());
        this.setResume(updateApplicant.getResume());
    }

    public void updateVacant(RecruitmentJobVacant recruitmentJobVacant) {
        this.setVacancies(Arrays.asList(recruitmentJobVacant));
    }
}