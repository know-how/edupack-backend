package com.edupack.admission.Models;

import com.edupack.admission.Models.Enums.ApplictionProgress;
import com.edupack.commons.enums.Gender;
import com.edupack.commons.jpa.Models.BaseEntity;
import com.edupack.admission.services.commands.CreateStudentCommand;
import com.edupack.commons.service.UserSource;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Getter;
import lombok.Setter;

import jakarta.persistence.*;

import java.time.LocalDate;
import java.util.Date;
import java.util.Date;

/**
 * @author knowhow
 * @Project IntelliJ IDEA
 * @Package com.edupack.hr.com.edupack.settings.com.edupack.projects.Models
 * @Date 9/11/2022
 */

@Getter
@Setter
@Entity
public class AdmissionStudent extends BaseEntity implements UserSource {
    /* Created by knowhow on 9/11/2022 */



    private String firstname;
    private String middlename;
    private String lastname;

    @Enumerated(EnumType.STRING)
    private Gender gender;

    private String studentNumber;
    private String nationalId;
    private String nationality;
    private String email;
    private Boolean is_active;

    @Enumerated(EnumType.STRING)
    private ApplictionProgress applicationStatus;

    private String applicationCode;

    private String pipelineStatus;

    @ManyToOne
    private AdmissionProgram program;

    @ManyToOne
    private AdmissionSession session;

    @ManyToOne
    private AdmissionStage stage;

    private String physicalAddress;
    private String contact;
    private String altcontact;

//    @Temporal(TemporalType.DATE)
//    @JsonFormat(pattern = "dd/MM/yyyy", shape = JsonFormat.Shape.STRING, timezone = "Africa/Harare", locale = "en_ZW")
//    private LocalDate joining_date;

    // @Temporal(TemporalType.DATE)
    @JsonFormat(pattern = "dd/MM/yyyy", shape = JsonFormat.Shape.STRING, timezone = "Africa/Harare", locale = "en_ZW")
    private LocalDate applicationDate;

    public static AdmissionStudent fromCommand(CreateStudentCommand createStudentCommand) {

        if (createStudentCommand == null) {
            return null;
        }
        AdmissionStudent admissionStudent = new AdmissionStudent();
        admissionStudent.update(createStudentCommand);

        return admissionStudent;
    }

    public void update(CreateStudentCommand createStudentCommand){
        this.setFirstname(createStudentCommand.getFirstname());
        this.setMiddlename(createStudentCommand.getMiddlename());
        this.setLastname(createStudentCommand.getLastname());
        this.setGender(createStudentCommand.getGender());
        this.setStudentNumber(createStudentCommand.getStudentNumber());
        this.setNationalId(createStudentCommand.getNationalId());
        this.setNationality(createStudentCommand.getNationality());
        this.setEmail(createStudentCommand.getEmail());
        this.setContact(createStudentCommand.getContact());
        this.setAltcontact(createStudentCommand.getAltcontact());
        this.setApplicationDate(createStudentCommand.getApplicationDate());
        this.setPhysicalAddress(createStudentCommand.getPhysicalAddress());
        this.setApplicationStatus(createStudentCommand.getApplicationStatus());
        this.setIs_active(false);
    }

    @Override
    @Transient // This is not a DB column, it's just for the interface
    public String getEmailForUserAccount() {
        return this.getEmail();
    }

    @Override
    @Transient
    public String getFullNameForUserAccount() {
        return this.getFirstname() + " " + this.getLastname();
    }

    @Override
    @Transient
    public String getUserSourceType() {
        return "STUDENT";
    }

}
 