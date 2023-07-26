package com.edupack.curriculummanagement.Models;

import com.edupack.commons.jpa.BaseEntity;
import com.edupack.curriculummanagement.Models.Enums.StudyMode;
import com.edupack.curriculummanagement.services.commands.CreateProgramCommand;
import com.edupack.hr.context.models.HumanResourceSubDepartment;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Getter;
import lombok.Setter;

import javax.persistence.*;
import java.util.Date;

/**
 * @author knowhow
 * @Project IntelliJ IDEA
 * @Package com.edupack.curriculummanagement.Models
 * @Date 23/7/2023
 */
@Entity
@Getter
@Setter
public class CurriculumProgram extends BaseEntity {
    /* Created by knowhow on 23/7/2023 */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String name;

    @Column(unique=true, nullable = false)
    private String code;

    @OneToOne
    private CurriculumOutcome curriculumOutcome;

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

    public static CurriculumProgram fromCommand(CreateProgramCommand createProgramCommand){
        if (createProgramCommand == null) {
            return null;
        }

        CurriculumProgram curriculumPrograms = new CurriculumProgram();
        curriculumPrograms.update(createProgramCommand);

        return curriculumPrograms;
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
 