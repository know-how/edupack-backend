package com.edupack.Recruitment.context.models;

import com.edupack.Recruitment.context.services.commands.CreateApplicant;
import com.edupack.commons.jpa.BaseEntity;
import com.edupack.enums.Gender;
import com.edupack.enums.MaritalStatus;
import com.edupack.enums.Status;
import com.edupack.enums.Title;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Getter;
import lombok.Setter;

import javax.persistence.*;
import java.util.ArrayList;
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
public
class RecruitmentApplicantDetail extends BaseEntity {
    /* Created by knowhow on 15/11/2022 */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private long id;

    @Column(nullable = false)
    private String firstname;

    private String middlename;

    @Column(nullable = false)
    @Enumerated(EnumType.STRING)
    private Title title;

    @Column(nullable = false)
    private String lastname;


    @Column(nullable = false)
    private String date_of_birth;

    @Column(nullable = false)
    private String nationality;

    @Column(unique = true)
    private String email;

    @Column(unique = true)
    private String address;

    @Column(unique = true, nullable = false)
    private String contact;

    @JsonIgnoreProperties(value = {"applications", "hibernateLazyInitializer"})
    @ManyToMany(fetch = FetchType.EAGER, cascade=CascadeType.ALL)
    @JoinTable(
            name="applicants_vacancies",
            joinColumns={@JoinColumn(name="APPLICANT_ID", referencedColumnName="ID")},
            inverseJoinColumns={@JoinColumn(name="VACANT_ID", referencedColumnName="ID")})
    private List<RecruitmentJobVacant> vacant = new ArrayList<>();

    @ManyToOne(fetch = FetchType.LAZY)
    @JsonIgnoreProperties(value = {"applications", "hibernateLazyInitializer"})
    private RecruitmentApplicantApprovalStage stage;

    //    @Column(unique = true)
    private String resume;

    @Enumerated(EnumType.STRING)
    private Status status;

    @Enumerated(EnumType.STRING)
    private MaritalStatus maritalStatus;

    @Enumerated(EnumType.STRING)
    private Gender gender;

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
        this.setDate_of_birth(updateApplicant.getDate_of_birth());
        this.setGender(updateApplicant.getGender());
        this.setContact(updateApplicant.getContact());
        this.setNationality(updateApplicant.getNationality());
        this.setStatus(updateApplicant.getStatus());
        this.setMaritalStatus(updateApplicant.getMaritalStatus());
        this.setResume(updateApplicant.getResume());
    }

    public void updateVacant(RecruitmentJobVacant recruitmentJobVacant) {
        this.setVacant(Arrays.asList(recruitmentJobVacant));
    }
}
 