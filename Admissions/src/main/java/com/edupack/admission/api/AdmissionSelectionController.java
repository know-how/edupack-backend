package com.edupack.admission.api;

import com.edupack.admission.Models.AdmissionStudent;
import com.edupack.admission.Repositories.AdmissionStudentRepository;
import com.edupack.admission.services.AdmissionWorkflowService;
import com.edupack.commons.exceptions.InvalidRequestException;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/admissions/selection")
@RequiredArgsConstructor
public class AdmissionSelectionController {

    private final AdmissionStudentRepository studentRepository;
    private final AdmissionWorkflowService workflow;

    @GetMapping("/candidates")
    public List<SelectionCandidate> candidates() {
        return studentRepository.findByDeletedIsFalseOrderByIdDesc().stream()
                .filter(workflow::hasCompletedInterview)
                .filter(student -> !isDecided(workflow.effectiveStatus(student)))
                .map(student -> new SelectionCandidate(
                        student.getId(),
                        workflow.applicantName(student),
                        workflow.programName(student),
                        workflow.latestScore(student),
                        workflow.latestScore(student),
                        workflow.effectiveStatus(student)))
                .toList();
    }

    @PostMapping("/approve")
    public void approve(@RequestBody List<Long> ids) {
        for (Long id : ids) {
            workflow.setStatus(findStudent(id), AdmissionWorkflowService.OFFER_GENERATED);
        }
    }

    @PostMapping("/reject")
    public void reject(@RequestBody List<Long> ids) {
        for (Long id : ids) {
            workflow.setStatus(findStudent(id), AdmissionWorkflowService.REJECTED);
        }
    }

    private boolean isDecided(String status) {
        return AdmissionWorkflowService.OFFER_GENERATED.equals(status)
                || AdmissionWorkflowService.MATRICULATED.equals(status)
                || AdmissionWorkflowService.REJECTED.equals(status);
    }

    private AdmissionStudent findStudent(long id) {
        return studentRepository.findById(id)
                .orElseThrow(() -> new InvalidRequestException("Applicant " + id + " does not exist"));
    }

    public record SelectionCandidate(
            Long id,
            String applicantName,
            String programName,
            Integer aggregateScore,
            Integer interviewScore,
            String status) {
    }
}
