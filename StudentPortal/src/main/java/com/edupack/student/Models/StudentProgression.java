package com.edupack.student.Models;

import com.edupack.admission.Models.AdmissionAcademicYear;
import com.edupack.admission.Models.AdmissionStudent;
import com.edupack.commons.jpa.Models.BaseEntity;
import lombok.Getter;
import lombok.Setter;

import jakarta.persistence.*;

/**
 * @author knowhow
 * @Project IntelliJ IDEA
 * @Package com.edupack.admission.com.edupack.settings.com.edupack.projects.Models
 * @Date 12/11/2022
 */
@Entity
@Getter
@Setter
public class StudentProgression extends BaseEntity {
    /* Created by knowhow on 12/11/2022 */


    @Column()
    private String decision;

    @ManyToOne
    private AdmissionAcademicYear academicYear;

    @ManyToOne
    private AdmissionStudent academicStudent;

}
 