package com.edupack.studentcontex.Models;

import com.edupack.admission.Models.AdmissionAcademicYear;
import com.edupack.admission.Models.AdmissionStudent;
import com.edupack.commons.jpa.BaseEntity;

import javax.persistence.*;
import java.util.List;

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
 