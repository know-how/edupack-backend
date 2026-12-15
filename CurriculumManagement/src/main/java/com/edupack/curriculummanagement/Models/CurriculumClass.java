package com.edupack.curriculummanagement.Models;

import com.edupack.commons.jpa.Models.BaseEntity;
import lombok.Getter;
import lombok.Setter;

import jakarta.persistence.Entity;
import jakarta.persistence.ManyToOne;

@Getter
@Setter
@Entity
public class CurriculumClass extends BaseEntity {

    private String name;

    @ManyToOne
    private CurriculumCourse course;

    private Long academicYearId;

    private Long semesterId;

    private Long instructorId;

    private Integer capacity;
}
