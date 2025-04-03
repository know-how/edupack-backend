package com.edupack.admission.Models;

import com.edupack.commons.jpa.Models.BaseEntity;
import com.edupack.admission.services.commands.CreateAcademicYear;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Getter;
import lombok.Setter;

import jakarta.persistence.*;

import java.time.LocalDate;
import java.util.Date;
import java.util.Date;
import java.util.List;

/**
 * @author knowhow
 * @Project IntelliJ IDEA
 * @Package com.edupack.admission.com.edupack.settings.com.edupack.projects.Models
 * @Date 12/11/2022
 */
@Getter
@Setter
@Entity
public class AdmissionAcademicYear  extends BaseEntity {
    /* Created by knowhow on 12/11/2022 */

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    @Temporal(TemporalType.DATE)
    @JsonFormat(pattern = "yyyy", shape = JsonFormat.Shape.STRING, timezone = "Africa/Harare", locale = "en_ZW")
    private LocalDate year;

    @OneToMany(fetch=FetchType.EAGER)
    private List<AdmissionSemester> semester;

    @Column(nullable = false)
    @Temporal(TemporalType.DATE)
    @JsonFormat(pattern = "dd/MM/yyyy", shape = JsonFormat.Shape.STRING, timezone = "Africa/Harare", locale = "en_ZW")
    private LocalDate semester_start;

    @Temporal(TemporalType.DATE)
    @JsonFormat(pattern = "dd/MM/yyyy", shape = JsonFormat.Shape.STRING, timezone = "Africa/Harare", locale = "en_ZW")
    private LocalDate semester_end;

    public static AdmissionAcademicYear fromCommand(CreateAcademicYear createAcademicYear){
        if (createAcademicYear == null) {
            return null;
        }
        AdmissionAcademicYear admissionAcademicYear = new AdmissionAcademicYear();
        admissionAcademicYear.update(createAcademicYear);
        return admissionAcademicYear;

    }

    private void update(CreateAcademicYear updateAcademicYear) {
        this.setYear(updateAcademicYear.getYear());
        this.setSemester_start(updateAcademicYear.getSemester_start());
        this.setSemester_end(updateAcademicYear.getSemester_end());
    }
}
 