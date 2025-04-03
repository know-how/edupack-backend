package com.edupack.curriculummanagement.Models;

import com.edupack.commons.jpa.Models.BaseEntity;
import com.edupack.curriculummanagement.services.commands.CreateCurriculumCourse;
import com.edupack.Hr.context.Models.HumanResourceEmployee;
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
public class CurriculumCourse extends BaseEntity {
    /* Created by knowhow on 23/7/2023 */

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    private CurriculumProgram curriculumProgram;

    @OneToOne
    private CurriculumOutcome curriculumOutcome;

//    @ManyToMany
//    private List<HumanResourceEmployee> employee;

    @ManyToOne
    @JoinColumn(name = "instructor_id")
    private HumanResourceEmployee instructor;

    private String title;

    @Column(unique = true)
    private String code;

    private String description;
    private String syllabus;

    public static CurriculumCourse fromCommand(CreateCurriculumCourse createCurriculumCourse){
        if (createCurriculumCourse == null) {
            return null;
        }

        CurriculumCourse curriculumCourses = new CurriculumCourse();
        curriculumCourses.update(createCurriculumCourse);

        return curriculumCourses;
    }

    public void update(CreateCurriculumCourse updateCourseCommand) {
        this.setTitle(updateCourseCommand.getTitle());
        this.setCode(updateCourseCommand.getCode());
        this.setDescription(updateCourseCommand.getDescription());
        this.setSyllabus(updateCourseCommand.getSyllabus());
    }

}
 