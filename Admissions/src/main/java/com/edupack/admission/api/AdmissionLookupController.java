package com.edupack.admission.api;

import com.edupack.admission.Models.AdmissionAcademicYear;
import com.edupack.admission.Repositories.AdmissionAcademicYearRepository;
import com.edupack.commons.lookup.LookupItem;
import com.edupack.commons.lookup.LookupPage;
import com.edupack.commons.lookup.LookupSupport;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@RestController
@Tag(name = "Admission Lookups")
@RequestMapping("/api/v1/admissions/setup")
@RequiredArgsConstructor
public class AdmissionLookupController {
    private final AdmissionAcademicYearRepository academicYearRepository;

    @GetMapping("/academic-years/lookup")
    @Transactional(readOnly = true)
    @Operation(summary = "Searchable lookup for admission academic years")
    public LookupPage academicYears(@RequestParam(required = false) String search,
                                    @RequestParam(defaultValue = "0") int page,
                                    @RequestParam(defaultValue = "20") int size) {
        List<LookupItem> items = academicYearRepository.findAll().stream()
                .filter(a -> !a.isDeleted())
                .map(a -> {
                    String year = a.getYear() == null ? "Academic year" : String.valueOf(a.getYear().getYear());
                    Map<String, Object> meta = new LinkedHashMap<>();
                    meta.put("year", a.getYear());
                    meta.put("semesterStart", a.getSemesterStart());
                    meta.put("semesterEnd", a.getSemesterEnd());
                    return new LookupItem(a.getId(), year, year, meta);
                }).toList();
        return LookupSupport.page(items, search, page, size);
    }
}
