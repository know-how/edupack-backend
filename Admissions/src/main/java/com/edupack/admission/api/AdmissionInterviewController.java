package com.edupack.admission.api;

import com.edupack.admission.Models.AdmissionInterview;
import com.edupack.admission.Models.AdmissionStudent;
import com.edupack.admission.Repositories.AdmissionInterviewRepository;
import com.edupack.admission.Repositories.AdmissionStudentRepository;
import com.edupack.admission.services.AdmissionDates;
import com.edupack.admission.services.AdmissionWorkflowService;
import com.edupack.admission.services.commands.CreateInterviewCommand;
import com.edupack.commons.exceptions.InvalidRequestException;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/api/v1/admissions/interviews")
@RequiredArgsConstructor
public class AdmissionInterviewController {

    private final AdmissionInterviewRepository interviewRepository;
    private final AdmissionStudentRepository studentRepository;
    private final AdmissionWorkflowService workflow;

    @GetMapping
    public List<InterviewView> all() {
        return interviewRepository.findAllByDeletedIsFalseOrderByScheduledDateDesc().stream()
                .map(this::toView)
                .toList();
    }

    @PostMapping
    public InterviewView create(@RequestBody CreateInterviewCommand command) {
        AdmissionStudent student = resolveStudent(command.getApplicantId());
        LocalDateTime date = AdmissionDates.parseLocalDateTime(command.getDate());
        if (date == null) {
            throw new InvalidRequestException("A valid interview date should be provided");
        }

        AdmissionInterview interview = new AdmissionInterview();
        interview.setStudent(student);
        interview.setProgram(student.getProgram());
        interview.setScheduledDate(date);
        interview.setInterviewer(command.getInterviewer());
        interview.setLocation(command.getLocation());
        interview.setStatus("SCHEDULED");

        AdmissionInterview saved = interviewRepository.save(interview);
        workflow.setStatus(student, AdmissionWorkflowService.INTERVIEW_SCHEDULED);
        return toView(saved);
    }

    @PatchMapping("/{id}/score")
    public void score(@PathVariable long id, @RequestBody ScoreCommand command) {
        AdmissionInterview interview = interviewRepository.findById(id)
                .orElseThrow(() -> new InvalidRequestException("Interview " + id + " does not exist"));
        if (command.getScore() == null || command.getScore() < 0 || command.getScore() > 100) {
            throw new InvalidRequestException("Score should be between 0 and 100");
        }
        interview.setScore(command.getScore());
        interview.setComments(command.getComments());
        interview.setStatus("COMPLETED");
        interviewRepository.save(interview);
    }

    private AdmissionStudent resolveStudent(String applicantRef) {
        if (applicantRef == null || applicantRef.isBlank()) {
            throw new InvalidRequestException("Applicant should be provided");
        }
        String reference = applicantRef.trim();
        if (reference.matches("\\d+")) {
            return studentRepository.findById(Long.parseLong(reference))
                    .orElseThrow(() -> new InvalidRequestException("Applicant " + reference + " does not exist"));
        }
        String lower = reference.toLowerCase();
        return studentRepository.findByDeletedIsFalseOrderByIdDesc().stream()
                .filter(student -> matches(student, lower))
                .findFirst()
                .orElseThrow(() -> new InvalidRequestException("Applicant " + reference + " does not exist"));
    }

    private boolean matches(AdmissionStudent student, String reference) {
        String fullName = ((student.getFirstname() == null ? "" : student.getFirstname()) + " "
                + (student.getLastname() == null ? "" : student.getLastname())).trim().toLowerCase();
        String code = student.getApplicationCode() == null ? "" : student.getApplicationCode().toLowerCase();
        String email = student.getEmail() == null ? "" : student.getEmail().toLowerCase();
        return fullName.equals(reference) || fullName.contains(reference)
                || code.equals(reference) || email.equals(reference);
    }

    private InterviewView toView(AdmissionInterview interview) {
        return new InterviewView(
                interview.getId(),
                interview.getStudent() == null ? null : workflow.applicantName(interview.getStudent()),
                interview.getProgram() == null || interview.getProgram().getProgram() == null
                        ? ""
                        : interview.getProgram().getProgram().getName(),
                AdmissionDates.format(interview.getScheduledDate()),
                interview.getInterviewer(),
                interview.getScore(),
                interview.getStatus());
    }

    @Data
    public static class ScoreCommand {
        private Integer score;
        private String comments;
    }

    public record InterviewView(
            Long id,
            String applicantName,
            String programName,
            String date,
            String interviewer,
            Integer score,
            String status) {
    }
}
