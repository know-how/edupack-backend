package com.edupack.workspace.models;

import com.edupack.commons.jpa.Models.BaseEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;

@Getter
@Setter
@Entity
@Table(name = "student_course_enrollment")
public class StudentCourseEnrollment extends BaseEntity {

    @Column(name = "student_id", nullable = false)
    private Long studentId;

    @Column(name = "course_id")
    private Long courseId;

    @Column(name = "academic_year_id")
    private Long academicYearId;

    @Column(name = "semester_id")
    private Long semesterId;

    @Column(name = "campus_id")
    private Long campusId;

    private String status = "ENROLLED";

    private String grade;

    private Integer credits = 0;

    @Column(name = "enrolled_date")
    private LocalDate enrolledDate;
}
