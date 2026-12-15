package com.edupack.workspace.models;

import com.edupack.commons.jpa.Models.BaseEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Entity
@Table(name = "lecturer_course_assignment")
public class LecturerCourseAssignment extends BaseEntity {

    @Column(name = "lecturer_id", nullable = false)
    private Long lecturerId;

    @Column(name = "course_id")
    private Long courseId;

    @Column(name = "academic_year_id")
    private Long academicYearId;

    @Column(name = "semester_id")
    private Long semesterId;

    @Column(name = "campus_id")
    private Long campusId;

    private String role = "LECTURER";

    @Column(name = "weekly_hours")
    private Integer weeklyHours = 0;

    private String status = "ACTIVE";
}
