package com.edupack.curriculummanagement.api;

import com.edupack.commons.exceptions.InvalidRequestException;
import com.edupack.curriculummanagement.Models.CurriculumGradingCriteria;
import com.edupack.curriculummanagement.Repositories.CurriculumGradingCriteriaRepository;
import com.edupack.curriculummanagement.services.commands.CreateCurriculumGradingCriteria;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/curriculum/setup/grading-criteria")
@RequiredArgsConstructor
public class CurriculumApiGradingCriteriaController {

    private final CurriculumGradingCriteriaRepository gradingCriteriaRepository;

    @GetMapping
    public Page<CurriculumGradingCriteria> page(@RequestParam(defaultValue = "0") int page,
                                                @RequestParam(defaultValue = "10") int size,
                                                @RequestParam(defaultValue = "") String searchQuery,
                                                @RequestParam(defaultValue = "id,asc") String[] sort) {
        return gradingCriteriaRepository.search(searchQuery == null ? "" : searchQuery,
                CurriculumApiSupport.pageable(page, size, sort));
    }

    @GetMapping("/all")
    public List<CurriculumGradingCriteria> all() {
        return gradingCriteriaRepository.findAll().stream().filter(criteria -> !criteria.isDeleted()).toList();
    }

    @GetMapping("/{id}")
    public CurriculumGradingCriteria byId(@PathVariable long id) {
        return find(id);
    }

    @PostMapping
    public CurriculumGradingCriteria create(@RequestBody CreateCurriculumGradingCriteria command) {
        CurriculumGradingCriteria criteria = new CurriculumGradingCriteria();
        apply(criteria, command);
        return gradingCriteriaRepository.save(criteria);
    }

    @PutMapping("/{id}")
    public CurriculumGradingCriteria update(@PathVariable long id, @RequestBody CreateCurriculumGradingCriteria command) {
        CurriculumGradingCriteria criteria = find(id);
        apply(criteria, command);
        return gradingCriteriaRepository.save(criteria);
    }

    @DeleteMapping("/{id}")
    public void softDelete(@PathVariable long id) {
        CurriculumGradingCriteria criteria = find(id);
        criteria.setDeleted(true);
        gradingCriteriaRepository.save(criteria);
    }

    @DeleteMapping("/hard/{id}")
    public void hardDelete(@PathVariable long id) {
        gradingCriteriaRepository.deleteById(id);
    }

    @GetMapping("/activate/{id}/{status}")
    public CurriculumGradingCriteria activate(@PathVariable long id, @PathVariable boolean status) {
        CurriculumGradingCriteria criteria = find(id);
        criteria.setActive(!status);
        return gradingCriteriaRepository.save(criteria);
    }

    private CurriculumGradingCriteria find(long id) {
        return gradingCriteriaRepository.findById(id)
                .orElseThrow(() -> new InvalidRequestException("Grading criteria " + id + " does not exist"));
    }

    private void apply(CurriculumGradingCriteria criteria, CreateCurriculumGradingCriteria command) {
        if (command.getTitle() == null || command.getTitle().isBlank()) {
            throw new InvalidRequestException("Grading criteria title should be provided");
        }
        criteria.setTitle(command.getTitle());
        criteria.setDescription(command.getDescription());
        criteria.setWeight(command.getWeight() == null ? 0 : command.getWeight());
    }
}
