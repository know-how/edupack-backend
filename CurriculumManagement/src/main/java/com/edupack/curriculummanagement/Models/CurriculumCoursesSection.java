package com.edupack.curriculummanagement.Models;

import com.edupack.commons.jpa.BaseEntity;
import com.edupack.curriculummanagement.services.commands.CreateCourseSectionCommand;
import com.edupack.Hr.context.Models.HumanResourceEmployee;
import lombok.Getter;
import lombok.Setter;

import jakarta.persistence.*;
import java.util.List;

/**
 * @author knowhow
 * @Project IntelliJ IDEA
 * @Package com.edupack.curriculummanagement.Models
 * @Date 23/7/2023
 */
@Entity
@Getter
@Setter
public class CurriculumCoursesSection extends BaseEntity {
    /* Created by knowhow on 23/7/2023 */

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne
    private CurriculumProgram curriculumProgram;

    @OneToOne
    private CurriculumOutcome curriculumOutcome;

    @ManyToMany
    private List<HumanResourceEmployee> employee;

    private String title;

    @Column(unique = true)
    private String code;

    public static CurriculumCoursesSection fromCommand(CreateCourseSectionCommand createCourseSectionCommand){
        if (createCourseSectionCommand == null) {
            return null;
        }

        CurriculumCoursesSection curriculumCoursesSection = new CurriculumCoursesSection();
        curriculumCoursesSection.update(createCourseSectionCommand);

        return curriculumCoursesSection;
    }

    public void update(CreateCourseSectionCommand updateCourseSectionCommand) {
        this.setTitle(updateCourseSectionCommand.getTitle());
        this.setCode(updateCourseSectionCommand.getCode());
    }

}
 