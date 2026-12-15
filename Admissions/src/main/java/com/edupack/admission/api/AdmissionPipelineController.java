package com.edupack.admission.api;

import com.edupack.admission.Models.AdmissionStudent;
import com.edupack.admission.Repositories.AdmissionStudentRepository;
import com.edupack.admission.services.AdmissionWorkflowService;
import com.edupack.commons.exceptions.InvalidRequestException;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/admissions")
@RequiredArgsConstructor
public class AdmissionPipelineController {

    private final AdmissionStudentRepository studentRepository;
    private final AdmissionWorkflowService workflow;

    @GetMapping("/pipeline")
    public List<PipelineCard> pipeline() {
        return studentRepository.findByDeletedIsFalseOrderByIdDesc().stream()
                .map(student -> new PipelineCard(
                        student.getId(),
                        workflow.applicantName(student),
                        workflow.effectiveStatus(student),
                        workflow.latestScore(student),
                        workflow.programName(student)))
                .toList();
    }

    @PatchMapping("/application/{id}/status")
    public void updateStatus(@PathVariable long id, @RequestBody StatusCommand command) {
        AdmissionStudent student = studentRepository.findById(id)
                .orElseThrow(() -> new InvalidRequestException("Applicant " + id + " does not exist"));
        if (command.getStatus() == null || command.getStatus().isBlank()) {
            throw new InvalidRequestException("Status should be provided");
        }
        workflow.setStatus(student, command.getStatus());
    }

    @Data
    public static class StatusCommand {
        private String status;
    }

    public record PipelineCard(
            Long id,
            String applicantName,
            String status,
            Integer score,
            String programName) {
    }
}
