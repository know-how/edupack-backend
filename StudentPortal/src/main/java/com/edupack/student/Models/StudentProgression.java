package com.edupack.student.Models;

import com.edupack.admission.Models.AdmissionAcademicYear;
import com.edupack.admission.Models.AdmissionStudent;
import com.edupack.commons.jpa.Models.BaseEntity;

import jakarta.persistence.*;

/**
 * @author knowhow
 * @Project IntelliJ IDEA
 * @Package com.edupack.admission.com.edupack.settings.com.edupack.projects.Models
 * @Date 12/11/2022
 */
@Entity
public class StudentProgression extends BaseEntity {
    /* Created by knowhow on 12/11/2022 */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private long id;

    @Column()
    private String decision;

    @OneToOne
    private AdmissionAcademicYear academicYear;

    @OneToOne
    private AdmissionStudent academicStudent;

}
 