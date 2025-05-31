package com.edupack.Recruitment.context.Models;

import com.edupack.Hr.context.Models.HumanResourceSection;
import com.edupack.Recruitment.context.services.commands.CreateVacant;
import com.edupack.commons.jpa.Models.BaseEntity;
import com.edupack.Hr.context.Models.HumanResourceDesignation;
import com.edupack.Hr.context.Models.HumanResourceSubDepartment;
import com.edupack.enums.EmploymentType;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Getter;
import lombok.Setter;

import jakarta.persistence.*;

import java.time.LocalDate;
import java.util.Date;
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
public class RecruitmentJobVacant extends BaseEntity {
    /* Created by knowhow on 15/11/2022 */

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private long id;

    @OneToOne
    @JsonIgnoreProperties(value = {"applications", "hibernateLazyInitializer"})
    private HumanResourceDesignation designation;

    @ManyToOne(fetch = FetchType.LAZY)
    @JsonIgnoreProperties(value = {"applications", "hibernateLazyInitializer"})
    private HumanResourceSubDepartment subDepartment;

    @ManyToOne(fetch = FetchType.LAZY)
    @JsonIgnoreProperties(value = {"applications", "hibernateLazyInitializer"})
    private HumanResourceSection section;

    @ManyToOne(fetch = FetchType.LAZY)
    @JsonIgnoreProperties(value = {"applications", "hibernateLazyInitializer"})
    private RecruitmentJobCategory category;

    @Temporal(TemporalType.DATE)
    @Column(nullable=false)
    @JsonFormat(pattern = "dd/MM/yyyy", shape = JsonFormat.Shape.STRING, timezone = "Africa/Harare", locale = "en_ZW")
    private LocalDate openingDate;

    @Temporal(TemporalType.DATE)
    @Column(nullable=false)
    @JsonFormat(pattern = "dd/MM/yyyy", shape = JsonFormat.Shape.STRING, timezone = "Africa/Harare", locale = "en_ZW")
    private LocalDate closingDate;
    //
    @Column(nullable=false)
    private Integer required;

    @Column(nullable=false)
    private String description;

    @Column(nullable=false)
    private Boolean departmentRequest;

    @Enumerated(EnumType.STRING)
    private EmploymentType jobType;

    @JsonIgnoreProperties(value = {"vacancies", "hibernateLazyInitializer"}) //changed to vacancies
    @ManyToMany(mappedBy = "vacancies", fetch = FetchType.EAGER)
    private List<RecruitmentApplicantDetail> applicants;

    public static RecruitmentJobVacant fromCommand(CreateVacant createVacant){
        if (createVacant == null) {
            return null;
        }
        RecruitmentJobVacant recruitmentJobVacant = new RecruitmentJobVacant();
        recruitmentJobVacant.update(createVacant);
        return recruitmentJobVacant;
    }

    public void update(CreateVacant updateVacant) {
        this.setDescription(updateVacant.getDescription());
        this.setRequired(updateVacant.getRequired());
        this.setClosingDate(updateVacant.getClosingDate());
        this.setOpeningDate(updateVacant.getOpeningDate());
        this.setDepartmentRequest(updateVacant.getDepartmentRequest());
        this.setJobType(updateVacant.getJobType());
    }

}