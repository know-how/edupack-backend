package com.edupack.admission.Models;

import com.edupack.commons.jpa.Models.BaseEntity;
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
public class AdmissionStudentQualification extends BaseEntity {
    /* Created by knowhow on 9/11/2022 */



    @ManyToOne
    private AdmissionStudent student;

    private String certificate;

    private String file;
}
 