package com.edupack.admission.api;

import com.edupack.admission.Models.AdmissionOffer;
import com.edupack.admission.Repositories.AdmissionOfferRepository;
import com.edupack.admission.services.AdmissionDates;
import com.edupack.admission.services.AdmissionWorkflowService;
import com.edupack.commons.exceptions.InvalidRequestException;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/admissions/offers")
@RequiredArgsConstructor
public class AdmissionOfferController {

    private final AdmissionOfferRepository offerRepository;
    private final AdmissionWorkflowService workflow;

    @GetMapping
    public List<OfferView> all() {
        return offerRepository.findAllByDeletedIsFalseOrderByDateIssuedDesc().stream()
                .map(this::toView)
                .toList();
    }

    @PatchMapping("/{id}/status")
    public void updateStatus(@PathVariable long id, @RequestBody AdmissionPipelineController.StatusCommand command) {
        AdmissionOffer offer = offerRepository.findById(id)
                .orElseThrow(() -> new InvalidRequestException("Offer " + id + " does not exist"));
        if (command.getStatus() == null || command.getStatus().isBlank()) {
            throw new InvalidRequestException("Status should be provided");
        }
        offer.setStatus(command.getStatus());
        offerRepository.save(offer);

        if (offer.getStudent() != null && "ACCEPTED".equalsIgnoreCase(command.getStatus())) {
            workflow.setStatus(offer.getStudent(), AdmissionWorkflowService.MATRICULATED);
        }
    }

    private OfferView toView(AdmissionOffer offer) {
        return new OfferView(
                offer.getId(),
                offer.getStudent() == null ? null : workflow.applicantName(offer.getStudent()),
                offer.getProgram() == null || offer.getProgram().getProgram() == null
                        ? ""
                        : offer.getProgram().getProgram().getName(),
                AdmissionDates.format(offer.getDateIssued()),
                AdmissionDates.format(offer.getExpiryDate()),
                offer.getStatus());
    }

    public record OfferView(
            Long id,
            String applicantName,
            String programName,
            String dateIssued,
            String expiryDate,
            String status) {
    }
}
