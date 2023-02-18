package com.edupack.admission.Models;

import com.edupack.admission.Models.Enums.StudyMode;
import com.edupack.commons.jpa.BaseEntity;
import com.edupack.hr.context.models.HumanResourceSection;
import com.edupack.admission.services.commands.CreateProgramCommand;
import com.edupack.hr.context.models.HumanResourceSubDepartment;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Getter;
import lombok.Setter;

import javax.persistence.*;
import java.util.Date;

/**
 * @author knowhow
 * @Project IntelliJ IDEA
 * @Package com.edupack.hr.com.edupack.settings.Models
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

    @Column(unique=true, nullable = false)
    private String name;

    @Column(unique=true, nullable = false)
    private String code;

    private String duration;

    @Temporal(TemporalType.DATE)
    @JsonFormat(pattern = "dd/MM/yyyy", shape = JsonFormat.Shape.STRING, timezone = "Africa/Harare", locale = "en_ZW")
    private Date applicationStartDate;

    @Temporal(TemporalType.DATE)
    @JsonFormat(pattern = "dd/MM/yyyy", shape = JsonFormat.Shape.STRING, timezone = "Africa/Harare", locale = "en_ZW")
    private Date applicationClosingDate;

    @ManyToOne(optional = false)
    private HumanResourceSubDepartment subDepartment;

    @Enumerated(EnumType.STRING)
    private StudyMode studyMode;

    private String description;

    public static AdmissionProgram fromCommand(CreateProgramCommand createProgramCommand){
        if (createProgramCommand == null) {
            return null;
        }

        AdmissionProgram admissionProgram = new AdmissionProgram();
        admissionProgram.update(createProgramCommand);

        return admissionProgram;
    }

    public void update(CreateProgramCommand updateProgramCommand) {
        this.setName(updateProgramCommand.getName());
        this.setCode(updateProgramCommand.getCode());
        this.setDuration(updateProgramCommand.getDuration());
        this.setApplicationStartDate(updateProgramCommand.getApplicationStartDate());
        this.setApplicationClosingDate(updateProgramCommand.getApplicationClosingDate());
        this.setDescription(updateProgramCommand.getDescription());
    }
}
 