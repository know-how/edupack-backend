package com.edupack.admission.api;

import com.edupack.admission.Models.AdmissionSemester;
import com.edupack.admission.Repositories.AdmissionSemesterRepository;
import com.edupack.admission.services.commands.CreateSemester;
import com.edupack.commons.exceptions.InvalidRequestException;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.web.bind.annotation.*;

import java.util.Collection;

@RestController
@RequestMapping("/api/v1/admissions/setup/semesters")
@RequiredArgsConstructor
public class AdmissionSetupSemesterController {

    private final AdmissionSemesterRepository semesterRepository;

    @GetMapping("/all")
    public Collection<AdmissionSemester> all() {
        return semesterRepository.findAllByDeletedIsFalse();
    }

    @GetMapping
    public Page<AdmissionSemester> page(@RequestParam(defaultValue = "0") int page,
                                        @RequestParam(defaultValue = "10") int size,
                                        @RequestParam(required = false) String query) {
        Pageable pageable = PageRequest.of(Math.max(page, 0), size <= 0 ? 10 : size, Sort.by("id").descending());
        return semesterRepository.search(query == null ? "" : query, pageable);
    }

    @PostMapping
    public AdmissionSemester create(@RequestBody CreateSemester command) {
        AdmissionSemester semester = new AdmissionSemester();
        apply(semester, command);
        return semesterRepository.save(semester);
    }

    @PutMapping("/{id}")
    public AdmissionSemester update(@PathVariable long id, @RequestBody CreateSemester command) {
        AdmissionSemester semester = semesterRepository.findById(id)
                .orElseThrow(() -> new InvalidRequestException("Semester " + id + " does not exist"));
        apply(semester, command);
        return semesterRepository.save(semester);
    }

    @DeleteMapping("/{id}")
    public void delete(@PathVariable long id) {
        semesterRepository.deleteById(id);
    }

    private void apply(AdmissionSemester semester, CreateSemester command) {
        if (command.getName() == null || command.getName().isBlank()) {
            throw new InvalidRequestException("Semester name should be provided");
        }
        semester.setName(command.getName());
        semester.setDescription(command.getDescription());
    }
}
