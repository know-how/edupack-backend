package com.edupack.admission.Models;

import com.edupack.commons.enums.Gender;
import com.edupack.commons.jpa.Models.BaseEntity;
import com.edupack.admission.services.commands.CreateStudentNextOfKeen;
import lombok.Getter;
import lombok.Setter;

import jakarta.persistence.*;

/**
 * @author knowhow
 * @Project IntelliJ IDEA
 * @Package com.edupack.hr.com.edupack.settings.com.edupack.projects.Models
 * @Date 9/11/2022
 */
@Getter
@Setter
@Entity
public class AdmissionStudentNextOfKeen extends BaseEntity {
    /* Created by knowhow on 9/11/2022 */

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String fullname;

    @Enumerated(EnumType.STRING)
    private Gender gender;

    private String relationship;
    private String phoneNumber;

    @ManyToOne
    private AdmissionStudent student;

    public static AdmissionStudentNextOfKeen fromCommand(CreateStudentNextOfKeen createStudentNextOfKeen){
        AdmissionStudentNextOfKeen admissionStudentNextOfKeen = new  AdmissionStudentNextOfKeen();
        admissionStudentNextOfKeen.update(createStudentNextOfKeen);

        return admissionStudentNextOfKeen;
    }

    public void update(CreateStudentNextOfKeen updateStudentNextOfKeen){
        this.setFullname(updateStudentNextOfKeen.getFullname());
        this.setGender(updateStudentNextOfKeen.getGender());
        this.setRelationship(updateStudentNextOfKeen.getRelationship());
        this.setPhoneNumber(updateStudentNextOfKeen.getPhoneNumber());
    }
}
 