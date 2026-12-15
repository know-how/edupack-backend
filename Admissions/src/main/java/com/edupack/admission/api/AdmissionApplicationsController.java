package com.edupack.admission.api;

import com.edupack.admission.Models.AdmissionApplicantDocument;
import com.edupack.admission.Models.AdmissionStudent;
import com.edupack.admission.Repositories.AdmissionApplicantDocumentRepository;
import com.edupack.admission.Repositories.AdmissionStudentQualificationRepository;
import com.edupack.admission.Repositories.AdmissionStudentRepository;
import com.edupack.admission.services.AdmissionDates;
import com.edupack.admission.services.AdmissionWorkflowService;
import com.edupack.commons.exceptions.InvalidRequestException;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/admissions")
@RequiredArgsConstructor
public class AdmissionApplicationsController {

    private final AdmissionStudentRepository studentRepository;
    private final AdmissionApplicantDocumentRepository documentRepository;
    private final AdmissionStudentQualificationRepository qualificationRepository;
    private final AdmissionWorkflowService workflow;

    @GetMapping("/applications")
    public Page<ApplicantView> applications(@RequestParam(defaultValue = "0") int page,
                                            @RequestParam(defaultValue = "10") int size,
                                            @RequestParam(required = false) String query) {
        Pageable pageable = PageRequest.of(Math.max(page, 0), size <= 0 ? 10 : size, Sort.by("id").descending());
        return studentRepository.search(query == null ? "" : query, pageable).map(this::toView);
    }

    @GetMapping("/applications/{id}")
    public ApplicantView applicant(@PathVariable long id) {
        return toView(findStudent(id));
    }

    @GetMapping("/application/{id}/documents")
    public List<DocumentView> documents(@PathVariable long id) {
        return documentRepository.findAllByStudent_IdAndDeletedIsFalseOrderByUploadedDateDesc(id)
                .stream().map(this::toView).toList();
    }

    @GetMapping("/students/{studentId}/qualifications")
    public List<QualificationView> qualifications(@PathVariable long studentId) {
        return qualificationRepository.findAllByStudent_IdAndDeletedIsFalseOrderByIdAsc(studentId)
                .stream()
                .map(qualification -> new QualificationView(
                        qualification.getId(),
                        qualification.getCertificate(),
                        qualification.getFile()))
                .toList();
    }

    private AdmissionStudent findStudent(long id) {
        return studentRepository.findById(id)
                .orElseThrow(() -> new InvalidRequestException("Applicant " + id + " does not exist"));
    }

    private ApplicantView toView(AdmissionStudent student) {
        return new ApplicantView(
                student.getId(),
                student.getApplicationCode() == null || student.getApplicationCode().isBlank()
                        ? "APP-" + student.getId()
                        : student.getApplicationCode(),
                student.getFirstname(),
                student.getLastname(),
                workflow.programName(student),
                student.getStage() == null ? workflow.effectiveStatus(student) : student.getStage().getName(),
                workflow.effectiveStatus(student),
                AdmissionDates.format(student.getApplicationDate()),
                student.getEmail(),
                student.getContact(),
                student.getNationalId(),
                student.getGender() == null ? null : student.getGender().name());
    }

    private DocumentView toView(AdmissionApplicantDocument document) {
        return new DocumentView(
                document.getId(),
                document.getStudent() == null ? null : workflow.applicantName(document.getStudent()),
                document.getDocumentType(),
                document.getStatus(),
                document.getLink(),
                AdmissionDates.format(document.getUploadedDate()));
    }

    public record ApplicantView(
            Long id,
            String code,
            String firstName,
            String lastName,
            String programName,
            String stage,
            String status,
            String applicationDate,
            String email,
            String contact,
            String nationalId,
            String gender) {
    }

    public record DocumentView(
            Long id,
            String applicantName,
            String documentType,
            String status,
            String link,
            String uploadedDate) {
    }

    public record QualificationView(Long id, String certificate, String file) {
    }
}
