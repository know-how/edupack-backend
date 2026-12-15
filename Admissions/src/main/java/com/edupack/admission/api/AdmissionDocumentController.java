package com.edupack.admission.api;

import com.edupack.admission.Models.AdmissionApplicantDocument;
import com.edupack.admission.Repositories.AdmissionApplicantDocumentRepository;
import com.edupack.admission.services.AdmissionDates;
import com.edupack.admission.services.AdmissionWorkflowService;
import com.edupack.commons.exceptions.InvalidRequestException;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/admissions/applications/documents")
@RequiredArgsConstructor
public class AdmissionDocumentController {

    private final AdmissionApplicantDocumentRepository documentRepository;
    private final AdmissionWorkflowService workflow;

    @GetMapping("/pending")
    public List<DocumentView> pending() {
        return documentRepository.findAllByStatusAndDeletedIsFalseOrderByUploadedDateDesc("PENDING").stream()
                .map(this::toView)
                .toList();
    }

    @PatchMapping("/{id}/verify")
    public void verify(@PathVariable long id, @RequestBody AdmissionPipelineController.StatusCommand command) {
        AdmissionApplicantDocument document = documentRepository.findById(id)
                .orElseThrow(() -> new InvalidRequestException("Document " + id + " does not exist"));
        if (command.getStatus() == null || command.getStatus().isBlank()) {
            throw new InvalidRequestException("Status should be provided");
        }
        document.setStatus(command.getStatus());
        documentRepository.save(document);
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

    public record DocumentView(
            Long id,
            String applicantName,
            String documentType,
            String status,
            String link,
            String uploadedDate) {
    }
}
