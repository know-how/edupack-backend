package com.edupack.curriculummanagement.api;

import com.edupack.commons.exceptions.InvalidRequestException;
import com.edupack.curriculummanagement.Models.CurriculumCategory;
import com.edupack.curriculummanagement.Repositories.CurriculumCategoryRepository;
import com.edupack.curriculummanagement.services.commands.CreateCurriculumCategory;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/curriculum/setup/categories")
@RequiredArgsConstructor
public class CurriculumApiCategoryController {

    private final CurriculumCategoryRepository categoryRepository;

    @GetMapping
    public Page<CurriculumCategory> page(@RequestParam(defaultValue = "0") int page,
                                         @RequestParam(defaultValue = "10") int size,
                                         @RequestParam(defaultValue = "") String searchQuery,
                                         @RequestParam(defaultValue = "id,asc") String[] sort) {
        return categoryRepository.search(searchQuery == null ? "" : searchQuery,
                CurriculumApiSupport.pageable(page, size, sort));
    }

    @GetMapping("/all")
    public List<CurriculumCategory> all() {
        return categoryRepository.findAll().stream().filter(category -> !category.isDeleted()).toList();
    }

    @GetMapping("/{id}")
    public CurriculumCategory byId(@PathVariable long id) {
        return find(id);
    }

    @PostMapping
    public CurriculumCategory create(@RequestBody CreateCurriculumCategory command) {
        CurriculumCategory category = new CurriculumCategory();
        apply(category, command);
        return categoryRepository.save(category);
    }

    @PutMapping("/{id}")
    public CurriculumCategory update(@PathVariable long id, @RequestBody CreateCurriculumCategory command) {
        CurriculumCategory category = find(id);
        apply(category, command);
        return categoryRepository.save(category);
    }

    @DeleteMapping("/{id}")
    public void softDelete(@PathVariable long id) {
        CurriculumCategory category = find(id);
        category.setDeleted(true);
        categoryRepository.save(category);
    }

    @DeleteMapping("/hard/{id}")
    public void hardDelete(@PathVariable long id) {
        categoryRepository.deleteById(id);
    }

    @GetMapping("/activate/{id}/{status}")
    public CurriculumCategory activate(@PathVariable long id, @PathVariable boolean status) {
        CurriculumCategory category = find(id);
        category.setActive(!status);
        return categoryRepository.save(category);
    }

    private CurriculumCategory find(long id) {
        return categoryRepository.findById(id)
                .orElseThrow(() -> new InvalidRequestException("Category " + id + " does not exist"));
    }

    private void apply(CurriculumCategory category, CreateCurriculumCategory command) {
        if (command.getCategory() == null || command.getCategory().isBlank()) {
            throw new InvalidRequestException("Category name should be provided");
        }
        category.setCategory(command.getCategory());
        category.setDescription(command.getDescription());
    }
}
