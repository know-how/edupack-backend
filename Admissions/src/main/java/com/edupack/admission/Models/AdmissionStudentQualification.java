package com.edupack.admission.Models;

import com.edupack.commons.jpa.Models.BaseEntity;

import jakarta.persistence.*;

/**
 * @author knowhow
 * @Project IntelliJ IDEA
 * @Package com.edupack.hr.com.edupack.settings.com.edupack.projects.Models
 * @Date 9/11/2022
 */
@Entity
public class AdmissionStudentQualification extends BaseEntity {
    /* Created by knowhow on 9/11/2022 */

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    private AdmissionStudent student;

    private String certificate;

    private String file;
}
 