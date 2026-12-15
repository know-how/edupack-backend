package com.edupack.curriculummanagement.Models;

import com.edupack.commons.jpa.Models.BaseEntity;
import lombok.Getter;
import lombok.Setter;

import jakarta.persistence.Entity;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.time.LocalTime;

@Getter
@Setter
@Entity
@Table(name = "curriculum_timetable")
public class CurriculumTimetableEntry extends BaseEntity {

    @ManyToOne
    private CurriculumClass curriculumClass;

    private String dayOfWeek;

    private LocalTime startTime;

    private LocalTime endTime;

    private String venue;
}
