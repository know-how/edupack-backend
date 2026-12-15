package com.edupack.curriculummanagement.api;

import com.edupack.commons.exceptions.InvalidRequestException;
import com.edupack.curriculummanagement.Models.CurriculumGradingCriteria;
import com.edupack.curriculummanagement.Models.CurriculumRubic;
import com.edupack.curriculummanagement.Repositories.CurriculumGradingCriteriaRepository;
import com.edupack.curriculummanagement.Repositories.CurriculumRubicRepository;
import com.edupack.curriculummanagement.services.commands.CreateCurriculumRubic;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/curriculum/setup/rubrics")
@RequiredArgsConstructor
public class CurriculumApiRubricController {

    private final CurriculumRubicRepository rubricRepository;
    private final CurriculumGradingCriteriaRepository gradingCriteriaRepository;

    @GetMapping
    public Page<CurriculumRubic> page(@RequestParam(defaultValue = "0") int page,
                                      @RequestParam(defaultValue = "10") int size,
                                      @RequestParam(defaultValue = "") String searchQuery,
                                      @RequestParam(defaultValue = "id,asc") String[] sort) {
        return rubricRepository.search(searchQuery == null ? "" : searchQuery,
                CurriculumApiSupport.pageable(page, size, sort));
    }

    @GetMapping("/all")
    public List<CurriculumRubic> all() {
        return rubricRepository.findAll().stream().filter(rubric -> !rubric.isDeleted()).toList();
    }

    @GetMapping("/{id}")
    public CurriculumRubic byId(@PathVariable long id) {
        return find(id);
    }

    @PostMapping
    public CurriculumRubic create(@RequestBody CreateCurriculumRubic command) {
        CurriculumRubic rubric = new CurriculumRubic();
        apply(rubric, command);
        return rubricRepository.save(rubric);
    }

    @PutMapping("/{id}")
    public CurriculumRubic update(@PathVariable long id, @RequestBody CreateCurriculumRubic command) {
        CurriculumRubic rubric = find(id);
        apply(rubric, command);
        return rubricRepository.save(rubric);
    }

    @DeleteMapping("/{id}")
    public void softDelete(@PathVariable long id) {
        CurriculumRubic rubric = find(id);
        rubric.setDeleted(true);
        rubricRepository.save(rubric);
    }

    @DeleteMapping("/hard/{id}")
    public void hardDelete(@PathVariable long id) {
        rubricRepository.deleteById(id);
    }

    @GetMapping("/activate/{id}/{status}")
    public CurriculumRubic activate(@PathVariable long id, @PathVariable boolean status) {
        CurriculumRubic rubric = find(id);
        rubric.setActive(!status);
        return rubricRepository.save(rubric);
    }

    private CurriculumRubic find(long id) {
        return rubricRepository.findById(id)
                .orElseThrow(() -> new InvalidRequestException("Rubric " + id + " does not exist"));
    }

    private void apply(CurriculumRubic rubric, CreateCurriculumRubic command) {
        if (command.getTitle() == null || command.getTitle().isBlank()) {
            throw new InvalidRequestException("Rubric title should be provided");
        }
        rubric.setTitle(command.getTitle());
        rubric.setDescription(command.getDescription());
        rubric.setLevel(command.getLevel());

        if (command.getGradingCriteria() != null) {
            CurriculumGradingCriteria grading = gradingCriteriaRepository.findById(command.getGradingCriteria())
                    .orElseThrow(() -> new InvalidRequestException("Grading criteria " + command.getGradingCriteria() + " does not exist"));
            rubric.setGradingCriteria(grading);
        } else {
            rubric.setGradingCriteria(null);
        }
    }
}
