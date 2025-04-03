package com.edupack.admission.Models;

import com.edupack.admission.services.commands.CreateAdmissionProgram;
import com.edupack.commons.jpa.Models.BaseEntity;
import com.edupack.curriculummanagement.Models.CurriculumProgram;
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
public class AdmissionProgram  extends BaseEntity {
    /* Created by knowhow on 9/11/2022 */

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;


    @Temporal(TemporalType.DATE)
    @JsonFormat(pattern = "dd/MM/yyyy", shape = JsonFormat.Shape.STRING, timezone = "Africa/Harare", locale = "en_ZW")
    private LocalDate applicationStartDate;

    @Temporal(TemporalType.DATE)
    @JsonFormat(pattern = "dd/MM/yyyy", shape = JsonFormat.Shape.STRING, timezone = "Africa/Harare", locale = "en_ZW")
    private LocalDate applicationClosingDate;

    @OneToOne
    private CurriculumProgram program;

    public static AdmissionProgram fromCommand(CreateAdmissionProgram createAdmissionProgram){
        if (createAdmissionProgram == null) {
            return null;
        }

        AdmissionProgram admissionProgram = new AdmissionProgram();
        admissionProgram.update(createAdmissionProgram);

        return admissionProgram;
    }

    public void update(CreateAdmissionProgram updateProgramCommand) {
        this.setApplicationStartDate(updateProgramCommand.getApplicationStartDate());
        this.setApplicationClosingDate(updateProgramCommand.getApplicationClosingDate());
    }
}
 