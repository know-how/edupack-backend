package com.edupack.curriculummanagement.Models;

import com.edupack.commons.jpa.Models.BaseEntity;
import com.edupack.curriculummanagement.services.commands.CreateCurriculumCourseResource;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

/**
 * @author knowhow
 * @Project IntelliJ IDEA
 * @Package com.edupack.curriculummanagement.Models
 * @Date 23/7/2023
 */
@Entity
@Setter
@Getter
public class CurriculumCourseResource extends BaseEntity {
    /* Created by knowhow on 23/7/2023 */

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String name;

    private String courseVideoLink;

    private String elibraryLink;

    @ManyToOne
    private CurriculumCourse curriculumCourse;

    public static CurriculumCourseResource fromCommand(CreateCurriculumCourseResource createCurriculumCourseResource) {
        if (createCurriculumCourseResource == null) {
            return null;
        }
        CurriculumCourseResource curriculumCourseResource = new CurriculumCourseResource();
        curriculumCourseResource.update(createCurriculumCourseResource);
        return curriculumCourseResource;
    }

    public void update(CreateCurriculumCourseResource curriculumCourseResource) {
        this.setName(curriculumCourseResource.getName());
        this.setCourseVideoLink(curriculumCourseResource.getCourseVideoLink());
        this.setElibraryLink(curriculumCourseResource.getElibraryLink());
    }
}
 