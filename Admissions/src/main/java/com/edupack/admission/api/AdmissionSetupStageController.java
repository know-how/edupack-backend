package com.edupack.admission.api;

import com.edupack.admission.Models.AdmissionStage;
import com.edupack.admission.Repositories.AdmissionStageRepository;
import com.edupack.admission.services.commands.CreateStageCommand;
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
public class AdmissionSetupStageController {

    private final AdmissionStageRepository stageRepository;

    @GetMapping({"/setup/stages", "/public/stages"})
    public List<AdmissionStage> all() {
        return stageRepository.findAllByDeletedIsFalseOrderByPriorityAsc();
    }

    @GetMapping("/setup/stages/page")
    public Page<AdmissionStage> page(@RequestParam(defaultValue = "0") int page,
                                     @RequestParam(defaultValue = "10") int size,
                                     @RequestParam(required = false) String query) {
        Pageable pageable = PageRequest.of(Math.max(page, 0), size <= 0 ? 10 : size, Sort.by("priority").ascending());
        return stageRepository.findByNameContainingIgnoreCaseAndDeletedIsFalse(query == null ? "" : query, pageable);
    }

    @PostMapping("/setup/stages")
    public AdmissionStage create(@RequestBody CreateStageCommand command) {
        AdmissionStage stage = AdmissionStage.fromCommand(command);
        if (stage.getPriority() == null) {
            stage.setPriority(nextPriority());
        }
        if (stage.getStageType() == null) {
            stage.setStageType("REVIEW");
        }
        return stageRepository.save(stage);
    }

    @PutMapping("/setup/stages/{id}")
    public AdmissionStage update(@PathVariable long id, @RequestBody CreateStageCommand command) {
        AdmissionStage stage = stageRepository.findById(id)
                .orElseThrow(() -> new InvalidRequestException("Stage " + id + " does not exist"));
        stage.update(command);
        return stageRepository.save(stage);
    }

    @PutMapping("/setup/stages/reorder")
    public void reorder(@RequestBody List<Long> orderedIds) {
        int priority = 1;
        for (Long id : orderedIds) {
            AdmissionStage stage = stageRepository.findById(id).orElse(null);
            if (stage != null) {
                stage.setPriority(priority++);
                stageRepository.save(stage);
            }
        }
    }

    @DeleteMapping("/setup/stages/{id}")
    public void delete(@PathVariable long id) {
        AdmissionStage stage = stageRepository.findById(id)
                .orElseThrow(() -> new InvalidRequestException("Stage " + id + " does not exist"));
        stage.setDeleted(true);
        stageRepository.save(stage);
    }

    private int nextPriority() {
        return stageRepository.findAllByDeletedIsFalseOrderByPriorityAsc().stream()
                .map(AdmissionStage::getPriority)
                .filter(priority -> priority != null)
                .max(Integer::compareTo)
                .orElse(0) + 1;
    }
}
