package com.edupack.Recruitment.context.models;

import com.edupack.Recruitment.context.models.enums.Status;
import com.edupack.Recruitment.context.services.commands.CreateApplicant;
import com.edupack.commons.jpa.BaseEntity;
import com.edupack.hr.context.models.Gender;
import lombok.Getter;
import lombok.Setter;

import javax.persistence.*;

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
     @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private long id;

     private String firstname;
     private String lastname;
     private String date_of_birth;
     private String nationality;

     @Column(unique = true)
     private String email;

    @Column(unique = true)
    private String contact;

    @ManyToOne(fetch = FetchType.LAZY)
    private RecruitmentJobVacant vacant;

    @Column(unique = true)
    private String resume;

    @Enumerated(EnumType.STRING)
    private Status status;

     @Enumerated(EnumType.STRING)
    private Gender gender;

     public static RecruitmentApplicantDetail fromCommand(CreateApplicant createApplicant){
         if (createApplicant == null) {
             return null;
         }

         RecruitmentApplicantDetail recruitmentApplicantDetail = new RecruitmentApplicantDetail();
         recruitmentApplicantDetail.update(createApplicant);
         return recruitmentApplicantDetail;
     }

    public void update(CreateApplicant updateApplicant) {
         this.setFirstname(updateApplicant.getFirstname());
         this.setLastname(updateApplicant.getLastname());
         this.setEmail(updateApplicant.getEmail());
         this.setDate_of_birth(updateApplicant.getDate_of_birth());
         this.setGender(updateApplicant.getGender());
         this.setContact(updateApplicant.getContact());
         this.setNationality(updateApplicant.getNationality());
         this.setStatus(updateApplicant.getStatus());
         this.setResume(updateApplicant.getResume());
    }
}
 