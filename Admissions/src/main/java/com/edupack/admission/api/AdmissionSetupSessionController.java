package com.edupack.admission.api;

import com.edupack.admission.Models.AdmissionAcademicYear;
import com.edupack.admission.Models.AdmissionSession;
import com.edupack.admission.Repositories.AdmissionAcademicYearRepository;
import com.edupack.admission.Repositories.AdmissionSessionRepository;
import com.edupack.admission.services.commands.CreateAdmissionSession;
import com.edupack.commons.exceptions.InvalidRequestException;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/admissions/setup/sessions")
@RequiredArgsConstructor
public class AdmissionSetupSessionController {

    private final AdmissionSessionRepository sessionRepository;
    private final AdmissionAcademicYearRepository academicYearRepository;

    @GetMapping("/all")
    public List<AdmissionSession> all() {
        return sessionRepository.findAllByDeletedIsFalseOrderByNameAsc();
    }

    @GetMapping
    public Page<AdmissionSession> page(@RequestParam(defaultValue = "0") int page,
                                       @RequestParam(defaultValue = "10") int size,
                                       @RequestParam(required = false) String query) {
        Pageable pageable = PageRequest.of(Math.max(page, 0), size <= 0 ? 10 : size, Sort.by("id").descending());
        return sessionRepository.search(query == null ? "" : query, pageable);
    }

    @PostMapping
    public AdmissionSession create(@RequestBody CreateAdmissionSession command) {
        AdmissionSession session = new AdmissionSession();
        apply(session, command);
        return sessionRepository.save(session);
    }

    @PutMapping("/{id}")
    public AdmissionSession update(@PathVariable long id, @RequestBody CreateAdmissionSession command) {
        AdmissionSession session = sessionRepository.findById(id)
                .orElseThrow(() -> new InvalidRequestException("Session " + id + " does not exist"));
        apply(session, command);
        return sessionRepository.save(session);
    }

    @PutMapping("/{id}/activate")
    public AdmissionSession activate(@PathVariable long id, @RequestParam boolean status) {
        AdmissionSession session = sessionRepository.findById(id)
                .orElseThrow(() -> new InvalidRequestException("Session " + id + " does not exist"));
        session.setActive(status);
        return sessionRepository.save(session);
    }

    @DeleteMapping("/{id}")
    public void delete(@PathVariable long id) {
        sessionRepository.deleteById(id);
    }

    private void apply(AdmissionSession session, CreateAdmissionSession command) {
        if (command.getName() == null || command.getName().isBlank()) {
            throw new InvalidRequestException("Session name should be provided");
        }
        AdmissionAcademicYear academicYear = command.getAcademicYearId() == null ? null
                : academicYearRepository.findById(command.getAcademicYearId())
                .orElseThrow(() -> new InvalidRequestException("Academic year " + command.getAcademicYearId() + " does not exist"));

        session.setName(command.getName());
        session.setAcademicYear(academicYear);
        session.setStartDate(command.getStartDate());
        session.setEndDate(command.getEndDate());
        session.setApplicationFeeAmount(command.getApplicationFeeAmount());
        session.setStatus(command.getStatus() == null || command.getStatus().isBlank() ? "Open" : command.getStatus());
    }
}
