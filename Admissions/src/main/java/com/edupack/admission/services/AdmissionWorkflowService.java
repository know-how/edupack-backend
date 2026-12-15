package com.edupack.admission.services;

import com.edupack.admission.Models.AdmissionOffer;
import com.edupack.admission.Models.AdmissionStudent;
import com.edupack.admission.Models.Enums.ApplictionProgress;
import com.edupack.admission.Repositories.AdmissionInterviewRepository;
import com.edupack.admission.Repositories.AdmissionOfferRepository;
import com.edupack.admission.Repositories.AdmissionStudentRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;

/**
 * Shared pipeline state transitions for the admissions screens. Keeps the
 * legacy {@link ApplictionProgress} enum (used by the dashboard) in sync with
 * the richer Kanban statuses used by the Angular application pipeline.
 */
@Service
@RequiredArgsConstructor
@Transactional
public class AdmissionWorkflowService {

    public static final String SUBMITTED = "SUBMITTED";
    public static final String UNDER_REVIEW = "UNDER_REVIEW";
    public static final String INTERVIEW_SCHEDULED = "INTERVIEW_SCHEDULED";
    public static final String OFFER_GENERATED = "OFFER_GENERATED";
    public static final String MATRICULATED = "MATRICULATED";
    public static final String PAYMENT_PENDING = "PAYMENT_PENDING";
    public static final String REJECTED = "REJECTED";

    private final AdmissionStudentRepository studentRepository;
    private final AdmissionInterviewRepository interviewRepository;
    private final AdmissionOfferRepository offerRepository;

    public String effectiveStatus(AdmissionStudent student) {
        if (student.getPipelineStatus() != null && !student.getPipelineStatus().isBlank()) {
            return student.getPipelineStatus();
        }
        ApplictionProgress status = student.getApplicationStatus();
        if (status == null) {
            return SUBMITTED;
        }
        return switch (status) {
            case NewApplicant -> SUBMITTED;
            case Processing -> UNDER_REVIEW;
            case Accepted -> OFFER_GENERATED;
            case Rejected -> REJECTED;
            case OnHold -> PAYMENT_PENDING;
            case Returned -> SUBMITTED;
        };
    }

    public Integer latestScore(AdmissionStudent student) {
        return interviewRepository.findFirstByStudent_IdAndDeletedIsFalseOrderByIdDesc(student.getId())
                .map(interview -> interview.getScore())
                .orElse(null);
    }

    public String applicantName(AdmissionStudent student) {
        String first = student.getFirstname() == null ? "" : student.getFirstname();
        String last = student.getLastname() == null ? "" : student.getLastname();
        String name = (first + " " + last).trim();
        return name.isEmpty() ? "Applicant" : name;
    }

    public String programName(AdmissionStudent student) {
        if (student.getProgram() == null || student.getProgram().getProgram() == null) {
            return "";
        }
        return student.getProgram().getProgram().getName();
    }

    public AdmissionStudent setStatus(AdmissionStudent student, String pipelineStatus) {
        student.setPipelineStatus(pipelineStatus);
        student.setApplicationStatus(toApplicationStatus(pipelineStatus));
        AdmissionStudent saved = studentRepository.save(student);

        if (OFFER_GENERATED.equals(pipelineStatus)) {
            ensureOffer(saved);
        }
        return saved;
    }

    public AdmissionOffer ensureOffer(AdmissionStudent student) {
        return offerRepository.findFirstByStudent_IdAndDeletedIsFalseOrderByIdDesc(student.getId())
                .orElseGet(() -> {
                    AdmissionOffer offer = new AdmissionOffer();
                    offer.setStudent(student);
                    offer.setProgram(student.getProgram());
                    offer.setDateIssued(LocalDate.now());
                    offer.setExpiryDate(LocalDate.now().plusDays(14));
                    offer.setStatus("Generated");
                    return offerRepository.save(offer);
                });
    }

    public boolean hasCompletedInterview(AdmissionStudent student) {
        return interviewRepository.countByStudent_IdAndStatusAndDeletedIsFalse(student.getId(), "COMPLETED") > 0;
    }

    private ApplictionProgress toApplicationStatus(String pipelineStatus) {
        if (pipelineStatus == null) {
            return ApplictionProgress.NewApplicant;
        }
        return switch (pipelineStatus) {
            case UNDER_REVIEW, INTERVIEW_SCHEDULED -> ApplictionProgress.Processing;
            case OFFER_GENERATED, MATRICULATED -> ApplictionProgress.Accepted;
            case PAYMENT_PENDING -> ApplictionProgress.OnHold;
            case REJECTED -> ApplictionProgress.Rejected;
            default -> ApplictionProgress.NewApplicant;
        };
    }
}
