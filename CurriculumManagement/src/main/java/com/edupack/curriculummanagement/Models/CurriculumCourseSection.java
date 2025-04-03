package com.edupack.curriculummanagement.Models;

import com.edupack.commons.jpa.Models.BaseEntity;
import com.edupack.curriculummanagement.services.commands.CreateCurriculumCourseSection;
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
public class CurriculumCourseSection extends BaseEntity {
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

    public static CurriculumCourseSection fromCommand(CreateCurriculumCourseSection createCurriculumCourseSection){
        if (createCurriculumCourseSection == null) {
            return null;
        }

        CurriculumCourseSection curriculumCourseSection = new CurriculumCourseSection();
        curriculumCourseSection.update(createCurriculumCourseSection);

        return curriculumCourseSection;
    }

    public void update(CreateCurriculumCourseSection updateCourseSectionCommand) {
        this.setTitle(updateCourseSectionCommand.getTitle());
        this.setCode(updateCourseSectionCommand.getCode());
    }

}
 