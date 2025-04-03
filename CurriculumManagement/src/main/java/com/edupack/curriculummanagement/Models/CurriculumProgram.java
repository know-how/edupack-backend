package com.edupack.curriculummanagement.Models;

import com.edupack.commons.jpa.Models.BaseEntity;
import com.edupack.curriculummanagement.Models.Enums.StudyMode;
import com.edupack.curriculummanagement.services.commands.CreateCurriculumProgram;
import com.edupack.Hr.context.Models.HumanResourceSubDepartment;
import lombok.Getter;
import lombok.Setter;

import jakarta.persistence.*;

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

    @ManyToOne(optional = false)
    private HumanResourceSubDepartment subDepartment;

    @Enumerated(EnumType.STRING)
    private StudyMode studyMode;

    private String description;

    public static CurriculumProgram fromCommand(CreateCurriculumProgram createCurriculumProgram){
        if (createCurriculumProgram == null) {
            return null;
        }

        CurriculumProgram curriculumPrograms = new CurriculumProgram();
        curriculumPrograms.update(createCurriculumProgram);

        return curriculumPrograms;
    }

    public void update(CreateCurriculumProgram updateProgramCommand) {
        this.setName(updateProgramCommand.getName());
        this.setCode(updateProgramCommand.getCode());
        this.setDuration(updateProgramCommand.getDuration());
        this.setDescription(updateProgramCommand.getDescription());
    }

}
 