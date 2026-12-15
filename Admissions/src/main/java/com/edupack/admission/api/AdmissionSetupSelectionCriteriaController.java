package com.edupack.admission.api;

import com.edupack.admission.Models.AdmissionSelectionCritea;
import com.edupack.admission.Repositories.AdmissionSelectionCriteriaRepository;
import com.edupack.admission.services.commands.CreateSelectionCriteriaCommand;
import com.edupack.commons.exceptions.InvalidRequestException;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/admissions/setup/selection-criteria")
@RequiredArgsConstructor
public class AdmissionSetupSelectionCriteriaController {

    private final AdmissionSelectionCriteriaRepository criteriaRepository;

    @GetMapping("/all")
    public List<AdmissionSelectionCritea> all() {
        return criteriaRepository.findAll().stream().filter(criteria -> !criteria.isDeleted()).toList();
    }

    @GetMapping
    public Page<AdmissionSelectionCritea> page(@RequestParam(defaultValue = "0") int page,
                                               @RequestParam(defaultValue = "10") int size,
                                               @RequestParam(required = false) String query) {
        Pageable pageable = PageRequest.of(Math.max(page, 0), size <= 0 ? 10 : size, Sort.by("id").descending());
        return criteriaRepository.search(query == null ? "" : query, pageable);
    }

    @PostMapping
    public AdmissionSelectionCritea create(@RequestBody CreateSelectionCriteriaCommand command) {
        AdmissionSelectionCritea criteria = new AdmissionSelectionCritea();
        apply(criteria, command);
        return criteriaRepository.save(criteria);
    }

    @PutMapping("/{id}")
    public AdmissionSelectionCritea update(@PathVariable long id, @RequestBody CreateSelectionCriteriaCommand command) {
        AdmissionSelectionCritea criteria = criteriaRepository.findById(id)
                .orElseThrow(() -> new InvalidRequestException("Selection criteria " + id + " does not exist"));
        apply(criteria, command);
        return criteriaRepository.save(criteria);
    }

    @DeleteMapping("/{id}")
    public void delete(@PathVariable long id) {
        criteriaRepository.deleteById(id);
    }

    private void apply(AdmissionSelectionCritea criteria, CreateSelectionCriteriaCommand command) {
        if (command.getName() == null || command.getName().isBlank()) {
            throw new InvalidRequestException("Criteria name should be provided");
        }
        criteria.setName(command.getName());
        criteria.setFormula(command.getFormula());
        criteria.setDescription(command.getDescription());
    }
}
