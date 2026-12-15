package com.edupack.curriculummanagement.api;

import com.edupack.commons.exceptions.InvalidRequestException;
import com.edupack.curriculummanagement.Models.CurriculumCategory;
import com.edupack.curriculummanagement.Models.CurriculumGradingCriteria;
import com.edupack.curriculummanagement.Models.CurriculumOutcome;
import com.edupack.curriculummanagement.Repositories.CurriculumCategoryRepository;
import com.edupack.curriculummanagement.Repositories.CurriculumGradingCriteriaRepository;
import com.edupack.curriculummanagement.Repositories.CurriculumOutcomeRepository;
import com.edupack.curriculummanagement.services.commands.CreateCurriculumOutcome;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/curriculum/setup/outcomes")
@RequiredArgsConstructor
public class CurriculumApiOutcomeController {

    private final CurriculumOutcomeRepository outcomeRepository;
    private final CurriculumCategoryRepository categoryRepository;
    private final CurriculumGradingCriteriaRepository gradingCriteriaRepository;

    @GetMapping
    public Page<CurriculumOutcome> page(@RequestParam(defaultValue = "0") int page,
                                        @RequestParam(defaultValue = "10") int size,
                                        @RequestParam(defaultValue = "") String searchQuery,
                                        @RequestParam(defaultValue = "id,asc") String[] sort) {
        return outcomeRepository.search(searchQuery == null ? "" : searchQuery,
                CurriculumApiSupport.pageable(page, size, sort));
    }

    @GetMapping("/all")
    public List<CurriculumOutcome> all() {
        return outcomeRepository.findAll().stream().filter(outcome -> !outcome.isDeleted()).toList();
    }

    @GetMapping("/{id}")
    public CurriculumOutcome byId(@PathVariable long id) {
        return find(id);
    }

    @PostMapping
    public CurriculumOutcome create(@RequestBody CreateCurriculumOutcome command) {
        CurriculumOutcome outcome = new CurriculumOutcome();
        apply(outcome, command);
        return outcomeRepository.save(outcome);
    }

    @PutMapping("/{id}")
    public CurriculumOutcome update(@PathVariable long id, @RequestBody CreateCurriculumOutcome command) {
        CurriculumOutcome outcome = find(id);
        apply(outcome, command);
        return outcomeRepository.save(outcome);
    }

    @DeleteMapping("/{id}")
    public void softDelete(@PathVariable long id) {
        CurriculumOutcome outcome = find(id);
        outcome.setDeleted(true);
        outcomeRepository.save(outcome);
    }

    @DeleteMapping("/hard/{id}")
    public void hardDelete(@PathVariable long id) {
        outcomeRepository.deleteById(id);
    }

    @GetMapping("/activate/{id}/{status}")
    public CurriculumOutcome activate(@PathVariable long id, @PathVariable boolean status) {
        CurriculumOutcome outcome = find(id);
        outcome.setActive(!status);
        return outcomeRepository.save(outcome);
    }

    private CurriculumOutcome find(long id) {
        return outcomeRepository.findById(id)
                .orElseThrow(() -> new InvalidRequestException("Outcome " + id + " does not exist"));
    }

    private void apply(CurriculumOutcome outcome, CreateCurriculumOutcome command) {
        if (command.getTitle() == null || command.getTitle().isBlank()) {
            throw new InvalidRequestException("Outcome title should be provided");
        }
        outcome.setTitle(command.getTitle());
        outcome.setDescription(command.getDescription());
        outcome.setLevel(command.getLevel());
        outcome.setAssessmentMethod(command.getAssessmentMethod());

        if (command.getCategory() != null) {
            CurriculumCategory category = categoryRepository.findById(command.getCategory())
                    .orElseThrow(() -> new InvalidRequestException("Category " + command.getCategory() + " does not exist"));
            outcome.setCategory(category);
        } else {
            outcome.setCategory(null);
        }

        if (command.getGradingCriteria() != null) {
            CurriculumGradingCriteria grading = gradingCriteriaRepository.findById(command.getGradingCriteria())
                    .orElseThrow(() -> new InvalidRequestException("Grading criteria " + command.getGradingCriteria() + " does not exist"));
            outcome.setGrading(grading);
        } else {
            outcome.setGrading(null);
        }
    }
}
