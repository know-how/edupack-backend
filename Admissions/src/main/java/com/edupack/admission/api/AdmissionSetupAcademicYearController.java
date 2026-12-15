package com.edupack.admission.api;

import com.edupack.admission.Models.AdmissionAcademicYear;
import com.edupack.admission.Models.AdmissionSemester;
import com.edupack.admission.Repositories.AdmissionAcademicYearRepository;
import com.edupack.admission.Repositories.AdmissionSemesterRepository;
import com.edupack.admission.services.AdmissionDates;
import com.edupack.admission.services.commands.CreateAcademicYearRequest;
import com.edupack.commons.exceptions.InvalidRequestException;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/admissions/setup/academic-years")
@RequiredArgsConstructor
public class AdmissionSetupAcademicYearController {

    private final AdmissionAcademicYearRepository academicYearRepository;
    private final AdmissionSemesterRepository semesterRepository;

    @GetMapping("/all")
    public List<Map<String, Object>> all() {
        return academicYearRepository.findAll().stream()
                .filter(year -> !year.isDeleted())
                .sorted(Comparator.comparing(AdmissionAcademicYear::getYear).reversed())
                .map(this::toView)
                .toList();
    }

    @GetMapping
    public Map<String, Object> page(@RequestParam(defaultValue = "0") int page,
                                    @RequestParam(defaultValue = "10") int size,
                                    @RequestParam(required = false) String query) {
        String term = query == null ? "" : query.trim().toLowerCase();
        List<Map<String, Object>> filtered = all().stream()
                .filter(view -> term.isEmpty()
                        || String.valueOf(view.get("year")).toLowerCase().contains(term)
                        || String.valueOf(view.get("semesterName")).toLowerCase().contains(term))
                .toList();

        int safeSize = size <= 0 ? 10 : size;
        int from = Math.min(Math.max(page, 0) * safeSize, filtered.size());
        int to = Math.min(from + safeSize, filtered.size());

        Map<String, Object> response = new LinkedHashMap<>();
        response.put("content", filtered.subList(from, to));
        response.put("totalElements", filtered.size());
        response.put("page", Math.max(page, 0));
        response.put("size", safeSize);
        return response;
    }

    @PostMapping
    public Map<String, Object> create(@RequestBody CreateAcademicYearRequest command) {
        AdmissionAcademicYear year = new AdmissionAcademicYear();
        apply(year, command);
        return toView(academicYearRepository.save(year));
    }

    @PutMapping("/{id}")
    public Map<String, Object> update(@PathVariable long id, @RequestBody CreateAcademicYearRequest command) {
        AdmissionAcademicYear year = academicYearRepository.findById(id)
                .orElseThrow(() -> new InvalidRequestException("Academic year " + id + " does not exist"));
        apply(year, command);
        return toView(academicYearRepository.save(year));
    }

    @DeleteMapping("/{id}")
    public void delete(@PathVariable long id) {
        academicYearRepository.deleteById(id);
    }

    private void apply(AdmissionAcademicYear year, CreateAcademicYearRequest command) {
        LocalDate parsedYear = AdmissionDates.parseYear(command.getYear());
        if (parsedYear == null) {
            throw new InvalidRequestException("Academic year should be provided");
        }
        if (command.getSemester() == null) {
            throw new InvalidRequestException("Please select a semester");
        }
        AdmissionSemester semester = semesterRepository.findById(command.getSemester())
                .orElseThrow(() -> new InvalidRequestException("Semester " + command.getSemester() + " does not exist"));

        year.setYear(parsedYear);
        year.setSemester(List.of(semester));
        year.setSemesterStart(command.getSemesterStart());
        year.setSemesterEnd(command.getSemesterEnd());
    }

    private Map<String, Object> toView(AdmissionAcademicYear year) {
        AdmissionSemester semester = year.getSemester() == null || year.getSemester().isEmpty()
                ? null
                : year.getSemester().get(0);

        Map<String, Object> view = new LinkedHashMap<>();
        view.put("id", year.getId());
        view.put("year", year.getYear() == null ? null : String.valueOf(year.getYear().getYear()));
        view.put("semester", semester == null ? null : Map.of("id", semester.getId(), "name", semester.getName()));
        view.put("semesterName", semester == null ? "" : semester.getName());
        view.put("semesterStart", AdmissionDates.format(year.getSemesterStart()));
        view.put("semesterEnd", AdmissionDates.format(year.getSemesterEnd()));
        return view;
    }
}
