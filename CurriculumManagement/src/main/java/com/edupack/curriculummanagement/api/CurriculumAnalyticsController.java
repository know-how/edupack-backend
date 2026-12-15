package com.edupack.curriculummanagement.api;

import com.edupack.Hr.context.Repositories.HumanResourceEmployeeRepository;
import com.edupack.curriculummanagement.Repositories.CurriculumClassRepository;
import com.edupack.curriculummanagement.Repositories.CurriculumCourseRepository;
import com.edupack.curriculummanagement.Repositories.CurriculumProgramRepository;
import com.edupack.curriculummanagement.Repositories.CurriculumTimetableRepository;
import com.edupack.curriculummanagement.Models.CurriculumTimetableEntry;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/curriculum/analytics")
@RequiredArgsConstructor
public class CurriculumAnalyticsController {

    private final CurriculumProgramRepository programRepository;
    private final CurriculumCourseRepository courseRepository;
    private final CurriculumClassRepository classRepository;
    private final HumanResourceEmployeeRepository employeeRepository;
    private final CurriculumTimetableRepository timetableRepository;

    @GetMapping
    public AnalyticsView analytics() {
        long activePrograms = programRepository.findAll().stream()
                .filter(program -> !program.isDeleted() && program.isActive())
                .count();
        long activeCourses = courseRepository.findAll().stream()
                .filter(course -> !course.isDeleted() && course.isActive())
                .count();
        long totalClasses = classRepository.findAll().stream()
                .filter(curriculumClass -> !curriculumClass.isDeleted())
                .count();
        long totalInstructors = employeeRepository.count();

        return new AnalyticsView(0, activeCourses, totalClasses, totalInstructors, activePrograms);
    }

    @GetMapping("/density")
    public List<DayDensity> density() {
        Map<String, Long> counts = new LinkedHashMap<>();
        for (String day : List.of("Monday", "Tuesday", "Wednesday", "Thursday", "Friday", "Saturday")) {
            counts.put(day, 0L);
        }
        for (CurriculumTimetableEntry entry : timetableRepository.findAllByDeletedIsFalseOrderByDayOfWeekAscStartTimeAsc()) {
            String day = normalizeDay(entry.getDayOfWeek());
            if (day != null) {
                counts.merge(day, 1L, Long::sum);
            }
        }
        List<DayDensity> result = new ArrayList<>();
        counts.forEach((day, count) -> result.add(new DayDensity(day.substring(0, 3), count)));
        return result;
    }

    private String normalizeDay(String raw) {
        if (raw == null || raw.isBlank()) {
            return null;
        }
        String normalized = raw.trim().toLowerCase(Locale.ROOT);
        for (String day : List.of("Monday", "Tuesday", "Wednesday", "Thursday", "Friday", "Saturday", "Sunday")) {
            if (day.toLowerCase(Locale.ROOT).equals(normalized) || day.substring(0, 3).toLowerCase(Locale.ROOT).equals(normalized)) {
                return day;
            }
        }
        return null;
    }

    public record AnalyticsView(
            long totalEnrolledStudents,
            long activeCourses,
            long totalClasses,
            long totalInstructors,
            long activePrograms) {
    }

    public record DayDensity(String day, long count) {
    }
}
